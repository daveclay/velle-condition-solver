package conditionsolver.tableau

import conditionsolver.conditions.Conditions
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import velle.Model
import velle.Parser

class RefusalsTest {
    private fun findings(spec: String, readHeld: Boolean = true): List<RefusalFinding> =
        Refusals(Conditions(Model(Parser.parse(spec.trimIndent())), readHeld)).run("test").findings

    private fun only(spec: String, rule: String, kind: RefusalKind, readHeld: Boolean = true): RefusalFinding {
        val all = findings(spec, readHeld).filter { it.rule == rule }
        assertEquals(1, all.size, all.toString())
        assertEquals(kind, all.single().kind, all.single().toString())
        return all.single()
    }

    // ── (a) A rule copies an act field into a record, and the act does not refuse the bad value ─────────

    @Test
    fun `a rule that copies a field the act does not bound is an error`() {
        val f = only(
            """
            transient act Reserve { slot: integer }
            shape Hold { slot: integer }
            never (Hold where slot < 0)
            rule MakeHold when Reserve { Hold from { slot: slot } }
            """,
            "MakeHold", RefusalKind.ERROR,
        )
        assertNotNull(f.witness)
    }

    // ── (b) The act refuses the same bound, so the rule is safe ─────────────────────────────────────────

    @Test
    fun `a rule that copies a field the act already bounds is safe`() {
        only(
            """
            transient act Reserve { slot: integer }
            never (Reserve where slot < 0)
            shape Hold { slot: integer }
            never (Hold where slot < 0)
            rule MakeHold when Reserve { Hold from { slot: slot } }
            """,
            "MakeHold", RefusalKind.SAFE,
        )
    }

    @Test
    fun `an assignment that copies an unbounded act field is an error and a bounded one is safe`() {
        val spec = """
            transient act Resize { item: one Item
                                   qty: integer }
            shape Item { qty: integer }
            never (Item where qty < 0)
            %s
            rule Apply when Resize { item.qty = qty }
        """
        only(spec.format(""), "Apply", RefusalKind.ERROR)
        only(spec.format("never (Resize where qty < 0)"), "Apply", RefusalKind.SAFE)
    }

    // ── (c) A unique key on a created shape with no guard at the door ───────────────────────────────────

    @Test
    fun `a unique key on a created shape with no guard at the door is an error`() {
        only(
            """
            transient act Claim { seat: integer }
            shape Seat { number: integer unique }
            rule Take when Claim { Seat from { number: seat } }
            """,
            "Take", RefusalKind.ERROR,
        )
    }

    @Test
    fun `a guard at the door that finds the taken seat makes the key safe`() {
        only(
            """
            transient act Claim { seat: integer }
            shape Seat { number: integer unique }
            never (Claim where exists (Seat where number == this.seat))
            rule Take when Claim { Seat from { number: seat } }
            """,
            "Take", RefusalKind.SAFE,
        )
    }

    // ── (d) A rule that the first rule sets off repairs the state ───────────────────────────────────────

    @Test
    fun `a rule that a later rule can repair may roll back`() {
        val f = only(
            """
            transient act Reserve { slot: integer }
            shape Hold { slot: integer }
            never (Hold where slot < 0)
            rule MakeHold when Reserve { Hold from { slot: slot } }
            shape Negative = Hold where slot < 0
            rule Clamp when Negative { slot = 0 }
            """,
            "MakeHold", RefusalKind.MAY_ROLL_BACK,
        )
        assertEquals(listOf("Clamp"), f.repairedBy)
    }

    // ── (e) Deleting a record that a required reference holds ──────────────────────────────────────────

    private val sellers = """
        shape Seller { name: text }
        shape Payout { seller: one Seller }
        transient act Close { seller: one Seller }
        %s
        rule ApplyClose when Close { delete seller }
    """

    @Test
    fun `deleting a record that a required reference holds is an error without a guard`() {
        val f = only(sellers.format(""), "ApplyClose", RefusalKind.ERROR)
        assertTrue("Payout.seller" in f.constraint, f.constraint)
    }

    @Test
    fun `a guard at the door that says the record is held makes the deletion safe`() {
        only(sellers.format("never (Close where seller is held)"), "ApplyClose", RefusalKind.SAFE)
        only(sellers.format("never (Close where exists Payout for seller)"), "ApplyClose", RefusalKind.SAFE, readHeld = false)
    }

    @Test
    fun `a rule that moves the reference and deletes the record is an error when another record may still hold it`() {
        only(
            """
            shape Seller { name: text }
            shape Payout { seller: one Seller }
            transient act HandOver { payout: one Payout
                                     departing: one Seller
                                     successor: one Seller }
            rule Apply when HandOver {
                payout.seller = successor
                delete departing
            }
            """,
            "Apply", RefusalKind.ERROR,
        )
    }

    // ── (f) A form that the first version does not follow ──────────────────────────────────────────────

    @Test
    fun `a constraint that sums the created shape gives could not tell with a reason`() {
        val f = only(
            """
            shape Account { name: text }
            shape Line { account: one Account
                         amount: integer }
            never (Account where sum(lines, amount) < 0)
            transient act Post { account: one Account
                                 amount: integer }
            rule Apply when Post { Line from { account: account, amount: amount } }
            """,
            "Apply", RefusalKind.COULD_NOT_TELL,
        )
        assertTrue("sums" in f.reason, f.reason)
    }

    @Test
    fun `a write inside a for each block gives could not tell`() {
        val f = only(
            """
            shape Account { name: text }
            shape Line { account: one Account
                         amount: integer }
            never (Line where amount < 0)
            transient act Post { account: one Account }
            rule Apply when Post {
                for each n from 1 to 3 { Line from { account: account, amount: n } }
            }
            """,
            "Apply", RefusalKind.COULD_NOT_TELL,
        )
        assertTrue("for each" in f.reason, f.reason)
    }

    // ── Writes that cannot hurt ─────────────────────────────────────────────────────────────────────────

    @Test
    fun `creating records that a constraint needs to be absent is safe without asking`() {
        val f = findings(
            """
            shape Hold { slot: integer }
            shape Release { hold: one Hold }
            shape Standing = Hold where not exists Release for this
            never (Standing where exists (Standing as other where other.slot == this.slot and not (other == this)))
            transient act Let { hold: one Hold }
            rule ApplyLet when Let { Release from { hold: hold } }
            """,
        ).single()
        assertEquals(RefusalKind.SAFE, f.kind)
    }
}
