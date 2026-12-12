package conditionsolver.tableau

import conditionsolver.conditions.Conditions
import conditionsolver.loadModel
import java.io.File
import kotlin.test.Test
import kotlin.test.assertIs
import kotlin.test.assertTrue
import velle.Model
import velle.Parser

/**
 * Tests of the witness search (`WitnessSearch.kt`). A witness is a sequence of transactions from empty books, every step run by `TransactionRun` and the
 * independent evaluator, and never by the tableau. The cases use the specs and the mutants of this project, and a few small specs written here.
 */
class WitnessSearchTest {
    private fun file(path: String) = Conditions(loadModel(File(path)), readHeld = true)
    private fun inline(spec: String) = Conditions(Model(Parser.parse(spec.trimIndent())))

    private fun findingsOf(conditions: Conditions, name: String) = Refusals(conditions).run(name).findings

    private fun search(conditions: Conditions, target: WitnessTarget, example: Example?, scheduled: Boolean, millis: Long = 8_000, rule: String? = null) =
        WitnessSearch(conditions, WitnessBounds(maxSteps = 8, millis = millis)).search(target, example, scheduled, rule)

    // ── The sweep ──

    @Test
    fun `the sweep of a published orphan is reached by a seller, a listing, a publication, and the closing of the seller`() {
        val spec = file("src/test/resources/witness/sweep-published.velle")
        val target = WitnessTarget("the sweep fires for a listing that is published") { before, _, result ->
            result.firings.any { it.rule == "SweepOrphans" && before.record(it.record)?.values?.get("isDraft") == ExBool(false) }
        }
        val found = assertIs<WitnessResult.Found>(search(spec, target, null, scheduled = false), "no witness")
        val words = (found.steps.map { it.text } + found.finalStep).joinToString("\n")
        // The act Listing may be committed already published (the field isDraft is an input), so the publication is not required on the way.
        val order = listOf("act Seller", "act Listing", "act CloseAccount").map { words.indexOf(it) }
        assertTrue(order.all { it >= 0 } && order == order.sorted(), words)
        assertTrue(found.steps.last().state.records.any { it.shape == "Listing" && it.values["isDraft"] == ExBool(false) }, words)
    }

    @Test
    fun `the sweep of the mutant of the moderation example is reached the same way`() {
        val spec = file("mutants/moderation/mod-sweep-all-listings.velle")
        val target = WitnessTarget("the sweep fires for a listing that is published") { before, _, result ->
            result.firings.any { it.rule == "SweepOrphanedDrafts" && before.record(it.record)?.values?.get("isDraft") == ExBool(false) }
        }
        assertIs<WitnessResult.Found>(search(spec, target, null, scheduled = false))
        // In the original example the sweep only fires for a draft, so the same target is out of reach.
        val original = file("../velle/examples/moderation/moderation.velle")
        val none = search(original, WitnessTarget("the sweep fires for a listing that is published") { before, _, result ->
            result.firings.any { it.rule == "SweepOrphanedDrafts" && before.record(it.record)?.values?.get("isDraft") == ExBool(false) }
        }, null, scheduled = false, millis = 3_000)
        assertTrue(none !is WitnessResult.Found, none.report())
    }

    // ── Findings of the checker ──

    @Test
    fun `mem-flag-offbyone - the scheduled error for ApplyCharge has a witness`() {
        val spec = file("mutants/membership/mem-flag-offbyone.velle")
        val finding = findingsOf(spec, "mem-flag-offbyone").single { it.rule == "ApplyCharge" && it.kind == RefusalKind.SCHEDULED_ERROR }
        val result = search(spec, WitnessTarget.forFinding(finding.rule, finding.constraint, scheduled = true), finding.witnessExample, scheduled = true)
        val found = assertIs<WitnessResult.Found>(result, result.report())
        // The last transaction is a run of the real rules, and the constraint of the finding is broken by it.
        assertTrue("4: never" in found.finalRun && "ApplyCharge" in found.finalRun, found.finalRun)
        assertTrue(found.length >= 3, result.report())
    }

    @Test
    fun `mem-open-guard-dropped - the false alarm for ApplyCharge has no witness`() {
        val spec = file("mutants/membership/mem-open-guard-dropped.velle")
        val finding = findingsOf(spec, "mem-open-guard-dropped").single { it.rule == "ApplyCharge" && it.kind == RefusalKind.SCHEDULED_ERROR }
        val result = search(spec, WitnessTarget.forFinding(finding.rule, finding.constraint, scheduled = true), finding.witnessExample, scheduled = true, millis = 4_000)
        assertIs<WitnessResult.NoWitness>(result, result.report())
    }

    @Test
    fun `subscription-overdraw - the scheduled error for Renew has a witness`() {
        val spec = file("examples/subscription-overdraw.velle")
        val finding = findingsOf(spec, "subscription-overdraw").single { it.kind == RefusalKind.SCHEDULED_ERROR }
        val result = search(spec, WitnessTarget.forFinding(finding.rule, finding.constraint, scheduled = true), finding.witnessExample, scheduled = true)
        assertIs<WitnessResult.Found>(result, result.report())
    }

    // ── Seeds, the door, and rollbacks ──

    private val gadgets = """
        shape Gadget { weight: integer }
        never (Gadget where weight < 0)
        transient act Use { gadget: one Gadget }
        rule Apply when Use { gadget.weight = gadget.weight - 1 }
    """

    @Test
    fun `a record from outside Velle is seeded, and a seed that breaks a prohibition is not allowed`() {
        val spec = inline(gadgets)
        val target = WitnessTarget.forFinding("Apply", "1: never (Gadget where weight < 0)", scheduled = false)
        val found = assertIs<WitnessResult.Found>(search(spec, target, null, scheduled = false))
        assertTrue(found.steps.first().text.startsWith("seed Gadget"), found.report())
        // No state on the way holds a gadget with a negative weight.
        for (step in found.steps) assertTrue(step.state.records.none { (it.values["weight"] as? ExNumber)?.value?.signum() == -1 }, found.report())
    }

    @Test
    fun `an act that a refusal turns away at the door changes nothing`() {
        val spec = """
            transient act Poke { n: integer }
            never (Poke where n < 0)
            shape Cell { v: integer }
            rule Apply when Poke { Cell from { v: n } }
            never (Cell where v < -100)
        """
        val target = WitnessTarget("a cell below zero is created") { _, _, result ->
            result.state.records.any { it.shape == "Cell" && (it.values["v"] as? ExNumber)?.value?.signum() == -1 }
        }
        // Without the refusal, a poke of -1 creates a cell below zero.
        val open = spec.replace("never (Poke where n < 0)\n", "")
        assertIs<WitnessResult.Found>(search(inline(open), target, null, scheduled = false, millis = 3_000))
        // With the refusal, the door turns every such poke away.
        val closed = search(inline(spec), target, null, scheduled = false, millis = 3_000)
        assertTrue(closed !is WitnessResult.Found, closed.report())
    }

    @Test
    fun `a transaction that ends forbidden is rolled back and leaves the books as they were`() {
        // A Use of a gadget that weighs 0 would leave a weight below zero, so the transaction is rolled back. No saved state ever holds such a gadget.
        val spec = inline(
            """
            shape Gadget { weight: integer }
            never (Gadget where weight < 0)
            transient act Use { gadget: one Gadget }
            rule Apply when Use { gadget.weight = gadget.weight - 1 }
            shape Mark { n: integer }
            transient act Touch { n: integer }
            rule Note when Touch { Mark from { n: n } }
            """,
        )
        val target = WitnessTarget("a gadget goes below zero in a saved state") { _, _, result -> result.broken.isEmpty() && result.state.records.any { it.shape == "Gadget" && (it.values["weight"] as? ExNumber)?.value?.signum() == -1 } }
        val result = search(spec, target, null, scheduled = false, millis = 3_000)
        assertTrue(result !is WitnessResult.Found, result.report())
    }
}
