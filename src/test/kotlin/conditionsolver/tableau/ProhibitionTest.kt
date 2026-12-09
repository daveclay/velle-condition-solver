package conditionsolver.tableau

import conditionsolver.conditions.Conditions
import conditionsolver.conditions.Not
import conditionsolver.map.RefinementMap
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import velle.Model
import velle.Parser

class ProhibitionTest {
    private fun conditions(spec: String) = Conditions(Model(Parser.parse(spec.trimIndent())))

    /** The verdict for the refinement [name] of [base] over [spec], under the setting [use]. */
    private fun verdict(spec: String, base: String, name: String, use: ProhibitionUse, nodeLimit: Int = 200): Verdict {
        val c = conditions(spec)
        return Tableau(c, nodeLimit = nodeLimit, prohibitionUse = use).canHold(base, c.expanded(c.refinement(name)!!.condition))
    }

    private fun assertContradictory(v: Verdict) = assertIs<Verdict.Contradictory>(v, v.toString())
    private fun assertNotContradictory(v: Verdict) = assertTrue(v !is Verdict.Contradictory, v.toString())

    private val off = ProhibitionUse.OFF
    private val own = ProhibitionUse.OWN_FIELDS
    private val all = ProhibitionUse.ALL

    // ── How a prohibition is resolved ───────────────────────────────────────

    @Test
    fun `a never describes the forbidden records, and a requires describes the records that break the requirement`() {
        val c = conditions(
            """
            act Item { qty: integer }
            never (Item where qty < 0)
            Item requires qty >= 0
            """,
        )
        val (never, requires) = c.prohibitions
        assertEquals("never", never.keyword)
        assertEquals("requires", requires.keyword)
        // Both state the same forbidden configuration: an Item whose quantity is below zero.
        assertEquals(never.condition, requires.condition)
    }

    @Test
    fun `a requirement on an optional value is broken when the value is absent`() {
        val c = conditions(
            """
            act Item { bonus: decimal? }
            Item requires bonus > 0
            """,
        )
        // The comparison bonus <= 0 is not the opposite of bonus > 0, because an absent bonus fails both; the forbidden form keeps the negation.
        val forbidden = c.prohibitions.single().condition
        assertIs<Not>(forbidden)
        val shape = "shape NoBonus = Item where bonus is none"
        val spec = "act Item { bonus: decimal? }\nItem requires bonus > 0\n$shape"
        assertContradictory(verdict(spec, "Item", "NoBonus", all))
        assertNotContradictory(verdict(spec, "Item", "NoBonus", off))
    }

    @Test
    fun `the role gate in an act header is a requirement`() {
        val c = conditions(
            """
            act Person { role: text }
            shape Administrator = Person where role == "admin"
            act Renew by Administrator { note: text }
            """,
        )
        val gate = c.prohibitions.single { it.decl.fromActorClause }
        assertEquals("requires", gate.keyword)
        assertEquals(setOf("Renew"), gate.bases)
        val forbidden = assertIs<Not>(c.expanded(gate.condition))
        assertTrue("Administrator" in forbidden.toString(), forbidden.toString())
    }

    // ── The tableau ─────────────────────────────────────────────────────────

    @Test
    fun `a prohibition on the subject empties a refinement that is built from the forbidden condition`() {
        val spec = """
            act Item { qty: integer }
            never (Item where qty < 0)
            shape Negative = Item where qty < 0
        """
        assertNotContradictory(verdict(spec, "Item", "Negative", off))
        val v = assertIs<Verdict.Contradictory>(verdict(spec, "Item", "Negative", own))
        assertEquals(listOf(1), v.prohibitions)
        assertTrue("prohibition 1" in v.explanation.joinToString(" "), v.explanation.toString())
        assertContradictory(verdict(spec, "Item", "Negative", all))
    }

    @Test
    fun `a prohibition that reads through a record field applies only under all`() {
        val spec = """
            act Customer { limit: decimal }
            act Order { amount: decimal
                        customer: one Customer }
            never (Order where amount > customer.limit)
            shape OverLimit = Order where amount > customer.limit
        """
        assertNotContradictory(verdict(spec, "Order", "OverLimit", off))
        assertNotContradictory(verdict(spec, "Order", "OverLimit", own))
        assertContradictory(verdict(spec, "Order", "OverLimit", all))
        val skipped = Tableau(conditions(spec), prohibitionUse = own).skippedProhibitions.single()
        assertTrue("customer" in skipped.reason, skipped.reason)
    }

    @Test
    fun `a prohibition about another shape applies to the record that the subject reaches`() {
        val spec = """
            act Customer { limit: decimal }
            act Order { amount: decimal
                        customer: one Customer }
            never (Customer where limit < 0)
            shape Odd = Order where customer.limit < 0
        """
        assertNotContradictory(verdict(spec, "Order", "Odd", off))
        assertContradictory(verdict(spec, "Order", "Odd", own))
        assertContradictory(verdict(spec, "Order", "Odd", all))
    }

    @Test
    fun `a prohibition applies to the elements that a collection rule creates`() {
        val spec = """
            act Order { note: text }
            act Line { order: one Order
                       qty: integer }
            never (Line where qty <= 0)
            shape EmptyLines = Order where exists (lines where qty <= 0)
            shape FullLines = Order where exists (lines where qty > 0)
        """
        assertNotContradictory(verdict(spec, "Order", "EmptyLines", off))
        assertContradictory(verdict(spec, "Order", "EmptyLines", own))
        assertContradictory(verdict(spec, "Order", "EmptyLines", all))
        assertNotContradictory(verdict(spec, "Order", "FullLines", all))
    }

    @Test
    fun `a requires prohibition is used like a never`() {
        val spec = """
            act Item { qty: integer }
            Item requires qty >= 0
            shape Negative = Item where qty < 0
        """
        assertNotContradictory(verdict(spec, "Item", "Negative", off))
        assertContradictory(verdict(spec, "Item", "Negative", own))
    }

    @Test
    fun `two prohibitions that together forbid every record leave the shape with no record`() {
        val spec = """
            act Item { qty: integer }
            never (Item where qty < 0)
            never (Item where qty >= 0)
            shape Big = Item where qty > 100
        """
        val c = conditions(spec)
        assertIs<Verdict.Possible>(Tableau(c, prohibitionUse = off).canHold("Item", conditionsolver.conditions.Always))
        for (use in listOf(own, all)) {
            val v = assertIs<Verdict.Contradictory>(Tableau(c, prohibitionUse = use).canHold("Item", conditionsolver.conditions.Always))
            assertEquals(listOf(1, 2), v.prohibitions)
        }
        val map = RefinementMap.build(c, "spec", Tableau(c, prohibitionUse = all))
        assertEquals(listOf("Item"), map.emptyShapes.map { it.name })
        assertEquals(listOf("Big"), map.bases.single().empty.map { it.name })
        assertTrue(RefinementMap.build(c, "spec", Tableau(c, prohibitionUse = off)).emptyShapes.isEmpty())
    }

    @Test
    fun `a prohibition whose negation keeps creating records ends at the node limit`() {
        val spec = """
            act Person { parent: one Person? }
            never (Person where count(Person where parent == this) == 0)
            shape Anyone = Person where parent is none
        """
        val c = conditions(spec)
        val tableau = Tableau(c, nodeLimit = 10, prohibitionUse = all)
        val v = tableau.canHold("Person", c.expanded(c.refinement("Anyone")!!.condition))
        assertIs<Verdict.CouldNotTell>(v)
        assertTrue(tableau.stats.questionsThatHitTheNodeLimit >= 1)
        assertEquals(1, tableau.stats.couldNotTell)
        assertNotContradictory(verdict(spec, "Person", "Anyone", off, nodeLimit = 10))
    }

    // ── Which prohibitions the own-fields setting keeps ─────────────────────

    @Test
    fun `own fields allow the subject's fields and refuse collections, records, and counts`() {
        val c = conditions(
            """
            act Drug { schedule: integer }
            act Fill { quantity: integer
                       drug: one Drug
                       paid: decimal
                       due: decimal
                       twin: one Fill? }
            never (Fill where quantity < 0)
            never (Fill where twin is some)
            never (Fill where paid < drug.schedule)
            never (Fill where count(Fill where twin == this) > 1)
            never (Fill where due > 0 and exists (Fill where quantity > 0))
            """,
        )
        val tableau = Tableau(c, prohibitionUse = own)
        assertEquals(listOf("1: never (Fill where quantity < 0)", "2: never (Fill where twin is some)"), tableau.usedProhibitions)
        assertEquals(listOf(3, 4, 5), tableau.skippedProhibitions.map { it.index })
        assertNull(tableau.skippedProhibitions.firstOrNull { it.index == 1 })
        assertNotNull(tableau.skippedProhibitions.first { it.index == 3 }.reason)
        assertEquals(5, Tableau(c, prohibitionUse = all).usedProhibitions.size)
        assertEquals(0, Tableau(c, prohibitionUse = off).usedProhibitions.size)
    }
}
