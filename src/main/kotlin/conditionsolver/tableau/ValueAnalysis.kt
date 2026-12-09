package conditionsolver.tableau

import conditionsolver.conditions.Arithmetic
import conditionsolver.conditions.AtLeast
import conditionsolver.conditions.AtMost
import conditionsolver.conditions.Compare
import conditionsolver.conditions.CompareOp
import conditionsolver.conditions.Condition
import conditionsolver.conditions.Count
import conditionsolver.conditions.DerivedValue
import conditionsolver.conditions.Field
import conditionsolver.conditions.Literal
import conditionsolver.conditions.Not
import conditionsolver.conditions.Present
import conditionsolver.conditions.Rewriter
import conditionsolver.conditions.Value
import conditionsolver.conditions.mayBeAbsent
import java.util.TreeMap

/*
 * Reasoning about comparisons without choosing any real value.
 *
 * Every comparison of a branch is turned into one or two linear inequalities over unknowns, where an unknown is a stored
 * field, a count, a sum, `now`, `today`, or a value that the reasoning cannot read (see Linearizer.kt). A derived value is
 * replaced by its definition, so `balance > 0` with `balance = total - paid` becomes `total - paid > 0`. Fourier-Motzkin
 * elimination (see FourierMotzkin.kt) then decides whether the inequalities can hold together.
 */

/** One fact that the linear reasoning uses: a comparison of the branch, or a background fact such as "a count is never negative". */
private class Fact(val entry: Entry?, val note: String?, val rows: List<Row>)

/** The answer of the linear reasoning for one branch. */
private class Analysis(
    val facts: List<Fact>,
    val unknowns: List<Atom>,
    /** The numbers of the facts that cannot hold together, or null when the facts can hold together. */
    val contradiction: Set<Int>?,
    /** Whether a set of values that meets every fact was found. */
    val witness: Boolean,
    /** The number of `!=` comparisons that were not checked because the branch has too many of them. */
    val unchecked: Int,
)

/**
 * What the tableau works out about the comparisons in one finished branch. The class reads every comparison atom of
 * the branch, decides which values must be present, turns the comparisons into linear inequalities, and looks for a
 * contradiction. [rowCap] is the largest number of inequalities that the elimination may hold at one time.
 */
internal class ValueAnalysis(private val b: Branch, private val rowCap: Int = DEFAULT_ROW_CAP) {
    private val entries = b.entries().map { it.second }
    private val compares = entries.filter { it.cond is Compare }
    private val absents = entries.filter { (it.cond as? Not)?.inner is Present }
    private val linearizer = Linearizer()

    /** The values that the atoms of the branch force to be present, each with the entries that show it. */
    private val knownPresent = LinkedHashMap<Value, List<Entry>>()

    init {
        // A positive ordered comparison, and an equality with a present value, can hold only when both sides are present.
        for (e in entries) (e.cond as? Present)?.let { markPresent(it.value, listOf(e)) }
        for (e in compares) {
            val c = e.cond as Compare
            if (c.op in ORDERED) { markPresent(c.left, listOf(e)); markPresent(c.right, listOf(e)) }
        }
        // An equality with a value that is present makes the other side present too. The step is repeated until nothing changes.
        do {
            var changed = false
            for (e in compares) {
                val c = e.cond as Compare
                if (c.op != CompareOp.EQ) continue
                for ((x, y) in listOf(c.left to c.right, c.right to c.left)) {
                    val why = presentBecause(x) ?: continue
                    if (!isPresent(y)) { markPresent(y, listOf(e) + why); changed = true }
                }
            }
        } while (changed)
    }

    private fun markPresent(v: Value, why: List<Entry>) {
        if (v in knownPresent) return
        knownPresent[v] = why
        // An arithmetic result is present only when every operand is present, and a derived value only when its definition is.
        if (v is Arithmetic) { markPresent(v.left, why); markPresent(v.right, why) }
        if (v is DerivedValue) markPresent(v.definition, why)
    }

    /** Whether the value is certainly present in this branch: a required value, a literal other than `none`, or a value that an atom forces to be present. */
    fun isPresent(v: Value): Boolean = presentBecause(v) != null

    private fun presentBecause(v: Value): List<Entry>? = when {
        !mayBeAbsent(v) -> emptyList()
        v in knownPresent -> knownPresent.getValue(v)
        else -> null
    }

    // ── The check ───────────────────────────────────────────────────────────

    /** Throws a [Clash] when the comparisons of the branch cannot all hold, and [LimitReached] when the elimination grows past the row limit. */
    fun check() {
        checkAbsent()
        val core = analysis().contradiction ?: return
        throw explain(analysis(), core)
    }

    /**
     * The reasons why a branch without a clash still cannot be called possible: the comparisons might hold over fractional
     * values without any set of whole-number values being found, or the branch has more `!=` comparisons than the reasoning
     * checks. The list is empty when a set of values that meets every comparison was found.
     */
    fun limitations(): List<String> {
        val a = analysis()
        if (a.contradiction != null) return emptyList()
        return buildList {
            if (!a.witness) {
                add(
                    if (a.unknowns.any { it.whole }) "the comparisons can hold over fractions, but no whole-number values that meet them all were found"
                    else "no values that meet all the comparisons were found",
                )
            }
            if (a.unchecked > 0) add("${a.unchecked} comparisons with != beyond the $MAX_SPLITS that the reasoning checks")
        }
    }

    private var cached: Analysis? = null

    private fun analysis(): Analysis {
        cached?.let { return it }
        val result = try {
            analyse()
        } catch (c: RowCapReached) {
            throw LimitReached("checking the comparisons needed more than the limit of ${c.cap} inequalities", rowCap = true)
        }
        cached = result
        return result
    }

    /** A value that must be absent cannot meet an ordered comparison or equal a present value. */
    private fun checkAbsent() {
        for (n in absents) {
            val v = ((n.cond as Not).inner as Present).value
            val why = knownPresent[v] ?: continue
            val first = why.firstOrNull() ?: continue
            val also = why.drop(1)
            val reasons = (listOf(first) + also).distinct().joinToString(" and ") { "${b.say(it.cond)}${b.tail(it)}" }
            throw Clash(
                listOf(
                    "${b.say(v)} must be absent${b.tail(n)}, but $reasons must hold, " +
                        "and a comparison like that holds only when the value is present.",
                ),
            )
        }
    }

    // ── Building and solving the system ────────────────────────────────────

    private fun analyse(): Analysis {
        val facts = ArrayList<Fact>()
        val index = LinkedHashMap<Atom, Int>()
        fun row(d: Lin, strict: Boolean, fact: Int): Row {
            val coefs = TreeMap<Int, Rational>()
            for ((a, c) in d.terms) coefs[index.getOrPut(a) { index.size }] = c
            return Row(coefs, d.const, strict, setOf(fact))
        }
        class Disequality(val fact: Int, val diff: Lin)
        val disequalities = ArrayList<Disequality>()

        for (e in compares) {
            val c = e.cond as Compare
            val l = linearizer.lin(c.left) ?: continue
            val r = linearizer.lin(c.right) ?: continue
            if (l.kind != r.kind) continue
            val i = facts.size
            when (c.op) {
                CompareOp.LE -> facts.add(Fact(e, null, listOf(row(r - l, false, i))))
                CompareOp.LT -> facts.add(Fact(e, null, listOf(row(r - l, true, i))))
                CompareOp.GE -> facts.add(Fact(e, null, listOf(row(l - r, false, i))))
                CompareOp.GT -> facts.add(Fact(e, null, listOf(row(l - r, true, i))))
                CompareOp.EQ ->
                    // Two values that might both be absent can be equal to each other, so only a present side links them.
                    if (isPresent(c.left) || isPresent(c.right)) facts.add(Fact(e, null, listOf(row(l - r, false, i), row(r - l, false, i))))
                // A `!=` holds on an absent value, so the comparison is used only when both sides are present.
                CompareOp.NE -> if (isPresent(c.left) && isPresent(c.right)) {
                    facts.add(Fact(e, null, emptyList()))
                    disequalities.add(Disequality(i, l - r))
                }
            }
        }
        // Background facts about the counts that appear in the comparisons.
        val counts = index.keys.filter { it.value is Count }
        for (a in counts) {
            val i = facts.size
            facts.add(Fact(null, "a count is never negative", listOf(row(Lin(Kind.NUM, Rational.ZERO, mapOf(a to Rational.ONE)), false, i))))
        }
        for (e in entries) {
            val (n, collection, atLeast) = when (val c = e.cond) {
                is AtLeast -> Triple(c.n, c.collection, true)
                is AtMost -> Triple(c.n, c.collection, false)
                else -> continue
            }
            val a = index.keys.firstOrNull { it.value == Count(collection) } ?: continue
            val i = facts.size
            val count = Lin(Kind.NUM, Rational.ZERO, mapOf(a to Rational.ONE))
            val bound = Lin(Kind.NUM, Rational.of(n), emptyMap())
            facts.add(Fact(e, null, listOf(row(if (atLeast) count - bound else bound - count, false, i))))
        }

        // The rows for both sides of each `!=` are made before the unknowns are listed, because a `!=` may mention an unknown that nothing else does.
        val checked = disequalities.take(MAX_SPLITS)
        val splits = checked.map { d -> row(-d.diff, true, d.fact) to row(d.diff, true, d.fact) }
        val unknowns = index.keys.toList()
        val solver = FourierMotzkin({ unknowns[it].whole }, rowCap)
        val base = facts.flatMap { it.rows }
        val cores = HashSet<Int>()
        var witness = false
        var feasible = false

        // Each `!=` is split into `<` and `>`. The facts have a contradiction when every combination of choices has one.
        fun search(chosen: List<Row>, k: Int): Boolean {
            val system = base + chosen
            when (val outcome = solver.solve(system)) {
                is Infeasible -> { cores.addAll(minimise(solver, system, outcome.origin)); return false }
                is Feasible -> {
                    if (k == checked.size) {
                        feasible = true
                        if (outcome.witness != null) witness = true
                        return outcome.witness != null
                    }
                    val (less, greater) = splits[k]
                    return search(chosen + less, k + 1) || search(chosen + greater, k + 1)
                }
            }
        }
        val found = search(emptyList(), 0)
        // The search stops at the first witness. Without one, the branch is contradictory when no combination of choices was feasible.
        val contradiction = if (!found && !feasible) cores else null
        return Analysis(facts, unknowns, contradiction, found, disequalities.size - checked.size)
    }

    /** Shrinks the set of facts behind a contradiction by dropping each fact in turn and checking that the rest still clash. */
    private fun minimise(solver: FourierMotzkin, system: List<Row>, origin: Set<Int>): Set<Int> {
        var core = origin
        for (fact in origin.sorted()) {
            if (fact !in core) continue
            val keep = core - fact
            val trial = system.filter { it.origin.single() in keep }
            val outcome = try { solver.solve(trial) } catch (c: RowCapReached) { continue }
            if (outcome is Infeasible) core = outcome.origin
        }
        return core
    }

    // ── Explaining a contradiction ──────────────────────────────────────────

    /** Prints a derived value by its name, and remembers the definition so that the sentence can give the definition once. */
    private inner class DerivedNamer : Rewriter() {
        val definitions = LinkedHashMap<Field, Value>()

        override fun value(v: Value): Value {
            if (v is DerivedValue) {
                val shown = v.field.copy(derived = false)
                if (shown !in definitions) {
                    definitions[shown] = v.definition // Reserves the place, so that a definition that mentions itself ends.
                    definitions[shown] = value(v.definition)
                }
                return shown
            }
            return super.value(v)
        }
    }

    private fun explain(a: Analysis, core: Set<Int>): Clash {
        val facts = core.sorted().map { a.facts[it] }
        val shown = facts.filter { it.entry != null }
        val background = facts.any { it.entry == null }
        simpleBounds(a, facts)?.let { return Clash(listOf(it)) }

        val namer = DerivedNamer()
        val parts = shown.map {
            val cond: Condition = namer.condition(it.entry!!.cond)
            "${b.say(cond)}${b.tail(it.entry)}"
        }
        val said = names(parts)
        val defined = namer.definitions.entries.joinToString(" and ") { (f, d) -> "${b.say(f)} = ${b.say(d)}" }
        val subject = if (background) "$said, together with the fact that a count is never negative," else said
        val withDefinitions = if (defined.isEmpty()) subject else "$subject, where $defined,"
        val unequal = facts.any { f -> f.entry != null && (f.entry.cond as? Compare)?.op == CompareOp.NE }
        val ending = when {
            parts.size == 1 && !background && unequal -> "cannot hold, because both sides are the same value"
            parts.size == 1 && !background -> "cannot hold, because the comparison is false whatever the values are"
            unequal -> "cannot hold together, because a != needs its two sides to differ and the other comparisons force them to be equal"
            else -> "cannot hold together"
        }
        return Clash(listOf("$withDefinitions $ending."))
    }

    /** The common case of one lower limit and one upper limit on a single value, which has a short sentence of its own. */
    private fun simpleBounds(a: Analysis, facts: List<Fact>): String? {
        if (facts.size != 2 || facts.any { it.entry == null || it.rows.size != 1 || it.rows[0].coefs.size != 1 }) return null
        val (x, y) = facts.map { it.rows[0] }
        val v = x.coefs.keys.single()
        if (y.coefs.keys.single() != v || x.coefs.getValue(v).signum() == y.coefs.getValue(v).signum()) return null
        val (low, high) = if (x.coefs.getValue(v).signum() > 0) x to y else y to x
        val lower = -low.const / low.coefs.getValue(v)
        val upper = -high.const / high.coefs.getValue(v)
        val room = lower < upper || (lower == upper && !low.strict && !high.strict)
        val whole = if (room && a.unknowns[v].whole) ", and no whole number fits between the two" else ""
        val said = names(facts.map { "${b.say(it.entry!!.cond)}${b.tail(it.entry)}" })
        val unknown = b.say(a.unknowns[v].value)
        return "$said cannot both hold, because together they need $unknown to be " +
            "${if (low.strict) "above" else "at least"} ${lower.toPlain()} and ${if (high.strict) "below" else "at most"} ${upper.toPlain()}$whole."
    }

    private fun names(parts: List<String>): String = when (parts.size) {
        1 -> parts[0]
        2 -> "${parts[0]} and ${parts[1]}"
        else -> parts.dropLast(1).joinToString(", ") + ", and " + parts.last()
    }

    // ── Which atoms the tableau understands exactly ────────────────────────

    /**
     * Whether the tableau reasons about the comparison exactly. Both sides must be written with stored fields, derived
     * values whose definitions are written with stored fields, literals, `today`, `now`, sums and differences of those, and
     * multiplication by a number written in the condition. A comparison that involves a count, a sum of a collection, a
     * product of two values, a function call, or a derived value that could not be expanded still feeds the
     * elimination, because the clashes found with the comparison are sound, but hidden facts (such as how a count relates to
     * the records of the collection) could still make the branch impossible, so the comparison is not exact.
     */
    fun isExactCompare(c: Compare): Boolean {
        if (isBoolean(c.left) || isBoolean(c.right)) return true
        val l = linearizer.lin(c.left)
        val r = linearizer.lin(c.right)
        if (l != null && r != null && l.kind == r.kind) {
            if ((l.atoms + r.atoms).any { !it.exact }) return false
            if (c.op == CompareOp.EQ || c.op == CompareOp.NE) {
                // Two values that might both be absent can be equal, and the tableau does not follow that.
                if (!isPresent(c.left) && !isPresent(c.right)) return false
            }
            return true
        }
        // A stored text compared for equality with a text literal.
        if (c.op == CompareOp.EQ || c.op == CompareOp.NE) {
            val (field, lit) = if (c.left is Field) c.left to c.right else c.right to c.left
            return lit is Literal && lit.kind == "text" && isStoredScalar(field)
        }
        return false
    }

    /** Whether the tableau reasons exactly about "the value is present" or "the value is absent". */
    fun isExactPresence(v: Value): Boolean = isStoredScalar(v)

    private fun isBoolean(v: Value) = v is Literal && v.kind == "boolean"

    companion object {
        const val DEFAULT_ROW_CAP = 2000

        /** The largest number of `!=` comparisons that are split into `<` and `>`. Each split can double the number of systems to solve. */
        const val MAX_SPLITS = 6

        private val ORDERED = setOf(CompareOp.LT, CompareOp.LE, CompareOp.GT, CompareOp.GE)
    }
}
