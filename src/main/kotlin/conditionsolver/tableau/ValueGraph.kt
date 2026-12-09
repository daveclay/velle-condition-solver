package conditionsolver.tableau

import conditionsolver.conditions.Arithmetic
import conditionsolver.conditions.Compare
import conditionsolver.conditions.CompareOp
import conditionsolver.conditions.Count
import conditionsolver.conditions.DerivedValue
import conditionsolver.conditions.Field
import conditionsolver.conditions.Literal
import conditionsolver.conditions.Not
import conditionsolver.conditions.Now
import conditionsolver.conditions.Present
import conditionsolver.conditions.RecordValue
import conditionsolver.conditions.Sum
import conditionsolver.conditions.Today
import conditionsolver.conditions.Value
import conditionsolver.conditions.mayBeAbsent
import java.math.BigDecimal
import velle.VType

/*
 * Reasoning about comparisons without choosing any real value.
 *
 * The tableau keeps a graph of how values relate to each other. Each node of the graph is a value that a
 * comparison uses as a whole, such as `this.balance`. A special node, ZERO, stands for the number 0, so that a
 * number written in a comparison becomes a distance from ZERO. An edge from `a` to `b` with the bound `(c, strict)`
 * says that `a <= b + c` (or `a < b + c` when the bound is strict). A contradiction is a loop in the graph whose
 * bounds add up to less than zero, or to exactly zero with at least one strict edge: such a loop forces a value to
 * be less than itself.
 */

/** The family of values that a comparison puts in order. Values of different kinds are never linked. */
internal enum class Kind { NUM, DATE, DATETIME, TIME, DURATION }

private fun kindOf(t: VType): Kind? = when (val inner = if (t is VType.Optional) t.inner else t) {
    is VType.Num -> Kind.NUM
    VType.DateT -> Kind.DATE
    VType.DateTimeT -> Kind.DATETIME
    VType.TimeT -> Kind.TIME
    VType.DurationT -> Kind.DURATION
    else -> null
}

private fun isIntegerType(t: VType): Boolean {
    val inner = if (t is VType.Optional) t.inner else t
    return inner is VType.Num && (inner.name == "integer" || inner.name == "long")
}

/** A node of the value graph: either the number zero, or a value used as a whole. */
internal sealed interface Term
internal data object ZeroTerm : Term
internal data class ValueTerm(val value: Value) : Term

/**
 * One side of a comparison, read as a [term] plus a fixed [offset]. For `this.amount + 2` the term is
 * `this.amount` and the offset is 2. For the literal 5 the term is ZERO and the offset is 5.
 * [integral] says that the whole side (term plus offset) is certainly a whole number.
 */
internal class Operand(val kind: Kind, val term: Term, val offset: BigDecimal, val integral: Boolean)

private fun numericLiteral(v: Value): Literal? = (v as? Literal)?.takeIf { it.kind == "integer" || it.kind == "decimal" }

/** Reads [v] as an [Operand], or returns null when the value is not one that the graph can order. */
internal fun operandOf(v: Value): Operand? {
    when (v) {
        is Literal -> {
            val lit = numericLiteral(v) ?: return null
            val n = runCatching { BigDecimal(lit.text) }.getOrNull() ?: return null
            return Operand(Kind.NUM, ZeroTerm, n, lit.kind == "integer")
        }
        is Field -> return kindOf(v.type)?.let { Operand(it, ValueTerm(v), BigDecimal.ZERO, isIntegerType(v.type)) }
        is DerivedValue -> return kindOf(v.field.type)?.let { Operand(it, ValueTerm(v), BigDecimal.ZERO, isIntegerType(v.field.type)) }
        is Count -> return Operand(Kind.NUM, ValueTerm(v), BigDecimal.ZERO, true)
        is Sum -> return Operand(Kind.NUM, ValueTerm(v), BigDecimal.ZERO, false)
        Now -> return Operand(Kind.DATETIME, ValueTerm(v), BigDecimal.ZERO, false)
        Today -> return Operand(Kind.DATE, ValueTerm(v), BigDecimal.ZERO, false)
        is Arithmetic -> {
            val left = operandOf(v.left)
            val right = operandOf(v.right)
            if (left == null || right == null || left.kind != Kind.NUM || right.kind != Kind.NUM) return null
            val rightIsLiteral = numericLiteral(v.right) != null
            val leftIsLiteral = numericLiteral(v.left) != null
            return when {
                // A term plus or minus a number written in the condition becomes the term with an offset.
                (v.op == "+" || v.op == "-") && rightIsLiteral ->
                    Operand(Kind.NUM, left.term, if (v.op == "+") left.offset + right.offset else left.offset - right.offset, left.integral && right.integral)
                v.op == "+" && leftIsLiteral -> Operand(Kind.NUM, right.term, left.offset + right.offset, left.integral && right.integral)
                // Any other arithmetic is a node of its own, which the graph cannot look inside.
                else -> Operand(Kind.NUM, ValueTerm(v), BigDecimal.ZERO, v.op in setOf("+", "-", "*") && left.integral && right.integral)
            }
        }
        else -> return null
    }
}

/** A limit `(value, strict)`. A strict limit counts as slightly smaller than the same limit that is not strict. */
internal data class Bound(val value: BigDecimal, val strict: Boolean) : Comparable<Bound> {
    override fun compareTo(other: Bound): Int {
        val c = value.compareTo(other.value)
        if (c != 0) return c
        return when {
            strict == other.strict -> 0
            strict -> -1
            else -> 1
        }
    }

    operator fun plus(other: Bound) = Bound(value + other.value, strict || other.strict)

    companion object {
        val ZERO = Bound(BigDecimal.ZERO, false)
    }
}

/**
 * One edge of the graph: `from <= to + bound`. [entry] is the condition in the branch that produced the edge, or
 * null for the fact that a count is never negative. [shown] is the bound as the author wrote the comparison, before
 * a strict bound on whole numbers was tightened by one, and [tightened] says whether that happened.
 */
internal class GraphEdge(val from: Int, val to: Int, val bound: Bound, val entry: Entry?, val shown: Bound, val tightened: Boolean)

/**
 * What the tableau works out about the comparisons in one finished branch. The class reads every comparison atom of
 * the branch, decides which values must be present, builds the value graph, and looks for a contradiction.
 */
internal class ValueAnalysis(private val b: Branch) {
    private val entries = b.entries().map { it.second }
    private val compares = entries.filter { it.cond is Compare }
    private val absents = entries.filter { (it.cond as? Not)?.inner is Present }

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
        // An arithmetic result is present only when every operand is present.
        if (v is Arithmetic) { markPresent(v.left, why); markPresent(v.right, why) }
    }

    /** Whether the value is certainly present in this branch: a required value, a literal other than `none`, or a value that an atom forces to be present. */
    fun isPresent(v: Value): Boolean = presentBecause(v) != null

    private fun presentBecause(v: Value): List<Entry>? = when {
        !mayBeAbsent(v) -> emptyList()
        v in knownPresent -> knownPresent.getValue(v)
        else -> null
    }

    // ── The check ───────────────────────────────────────────────────────────

    /** Throws a [Clash] when the comparisons of the branch cannot all hold. */
    fun check() {
        checkAbsent()
        checkGraph()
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

    private class Graph(val nodes: List<Term>) {
        val index = nodes.withIndex().associate { it.value to it.index }
        val size get() = nodes.size
        val edges = ArrayList<GraphEdge>()
    }

    private fun buildGraph(): Pair<Graph, List<Triple<Entry, Operand, Operand>>> {
        val terms = LinkedHashSet<Term>()
        terms.add(ZeroTerm)
        class Pending(val e: Entry, val op: CompareOp, val l: Operand, val r: Operand)
        val pending = mutableListOf<Pending>()
        for (e in compares) {
            val c = e.cond as Compare
            val l = operandOf(c.left) ?: continue
            val r = operandOf(c.right) ?: continue
            if (l.kind != r.kind) continue
            // Dates, times, and durations are ordered as whole terms, with no offsets.
            if (l.kind != Kind.NUM && (l.term == ZeroTerm || r.term == ZeroTerm)) continue
            terms.add(l.term); terms.add(r.term)
            pending.add(Pending(e, c.op, l, r))
        }
        val g = Graph(terms.toList())
        fun edge(from: Operand, to: Operand, strict: Boolean, e: Entry) {
            // from + offset (<=|<) to + offset, which is: from.term <= to.term + (to.offset - from.offset)
            val c = to.offset - from.offset
            val shown = Bound(c, strict)
            val tighten = strict && from.integral && to.integral
            val bound = if (tighten) Bound(c - BigDecimal.ONE, false) else shown
            g.edges.add(GraphEdge(g.index.getValue(from.term), g.index.getValue(to.term), bound, e, shown, tighten))
        }
        val notEqual = mutableListOf<Triple<Entry, Operand, Operand>>()
        for (p in pending) {
            when (p.op) {
                CompareOp.LE -> edge(p.l, p.r, false, p.e)
                CompareOp.LT -> edge(p.l, p.r, true, p.e)
                CompareOp.GE -> edge(p.r, p.l, false, p.e)
                CompareOp.GT -> edge(p.r, p.l, true, p.e)
                CompareOp.EQ -> {
                    // Two values that might both be absent can be equal to each other, so only a present side links them.
                    val c = p.e.cond as Compare
                    if (isPresent(c.left) || isPresent(c.right)) { edge(p.l, p.r, false, p.e); edge(p.r, p.l, false, p.e) }
                }
                CompareOp.NE -> notEqual.add(Triple(p.e, p.l, p.r))
            }
        }
        // A count is never negative: ZERO <= count + 0.
        for ((i, t) in g.nodes.withIndex()) {
            if (t is ValueTerm && t.value is Count) g.edges.add(GraphEdge(0, i, Bound.ZERO, null, Bound.ZERO, false))
        }
        return g to notEqual
    }

    private fun checkGraph() {
        val (g, notEqual) = buildGraph()
        val n = g.size
        val dist = Array(n) { Array<Bound?>(n) { null } }
        val path = Array(n) { Array<List<GraphEdge>>(n) { emptyList() } }
        for (i in 0 until n) dist[i][i] = Bound.ZERO
        for (e in g.edges) {
            val old = dist[e.from][e.to]
            if (old == null || e.bound < old) { dist[e.from][e.to] = e.bound; path[e.from][e.to] = listOf(e) }
        }
        fun negativeLoop(): Int? = (0 until n).firstOrNull { dist[it][it]!! < Bound.ZERO }
        negativeLoop()?.let { throw loopClash(g, path[it][it]) }
        for (k in 0 until n) {
            for (i in 0 until n) {
                val ik = dist[i][k] ?: continue
                for (j in 0 until n) {
                    val kj = dist[k][j] ?: continue
                    val through = ik + kj
                    val old = dist[i][j]
                    if (old == null || through < old) { dist[i][j] = through; path[i][j] = path[i][k] + path[k][j] }
                }
            }
            negativeLoop()?.let { throw loopClash(g, path[it][it]) }
        }
        // `a != b` clashes when the closure forces a and b to be equal, and both sides are certainly present.
        for ((e, l, r) in notEqual) {
            val c = e.cond as Compare
            if (!isPresent(c.left) || !isPresent(c.right)) continue
            val i = g.index.getValue(l.term)
            val j = g.index.getValue(r.term)
            val up = dist[i][j] ?: continue
            val down = dist[j][i] ?: continue
            if (up <= Bound(r.offset - l.offset, false) && down <= Bound(l.offset - r.offset, false)) {
                val chain = (path[i][j] + path[j][i]).mapNotNull { it.entry }.distinct()
                val said = "${b.say(c)}${b.tail(e)}"
                if (chain.isEmpty()) {
                    throw Clash(listOf("$said cannot hold, because both sides are the same value."))
                }
                throw Clash(listOf("$said and ${say(chain)} cannot all hold, because the other comparisons force the two sides to be equal."))
            }
        }
    }

    private fun say(entries: List<Entry>): String = names(entries.map { "${b.say(it.cond)}${b.tail(it)}" })

    private fun names(parts: List<String>): String = when (parts.size) {
        1 -> parts[0]
        2 -> "${parts[0]} and ${parts[1]}"
        else -> parts.dropLast(1).joinToString(", ") + ", and " + parts.last()
    }

    /** The clash for a loop of edges whose bounds add up to less than zero, or to zero with a strict edge. */
    private fun loopClash(g: Graph, loop: List<GraphEdge>): Clash {
        val used = loop.mapNotNull { it.entry }.distinct()
        val never = loop.any { it.entry == null }
        val said = say(used)
        val all = if (used.size == 1) "" else if (used.size == 2) "both" else "all"
        val cannot = if (all.isEmpty()) "cannot hold" else "cannot $all hold"
        val subject = if (never) "$said, together with the fact that a count is never negative," else said
        return Clash(listOf("$subject $cannot, because ${reason(g, loop)}."))
    }

    private fun reason(g: Graph, loop: List<GraphEdge>): String {
        val zero = g.index.getValue(ZeroTerm)
        val real = loop.filter { it.entry != null }
        // The common case: one lower limit and one upper limit on a single value.
        if (loop.size == 2 && loop.any { it.from == zero } && loop.any { it.to == zero }) {
            val low = loop.first { it.from == zero }
            val high = loop.first { it.to == zero }
            if (low.entry != null && high.entry != null && low.to == high.from) {
                val lower = -low.shown.value
                val upper = high.shown.value
                val whole = if (low.tightened || high.tightened) ", and no whole number fits between the two" else ""
                return "together they need a value ${if (low.shown.strict) "above" else "of at least"} ${plain(lower)} " +
                    "and ${if (high.shown.strict) "below" else "of at most"} ${plain(upper)}$whole"
            }
        }
        if (real.size < loop.size) return "a count cannot go below zero, and the comparisons put the count below zero"
        return "following them around in a circle would make a value smaller than itself"
    }

    private fun plain(n: BigDecimal) = n.stripTrailingZeros().toPlainString()

    // ── Which atoms the tableau understands exactly ────────────────────────

    /**
     * Whether the tableau reasons about the comparison exactly. The two sides must be stored values, literals, today,
     * now, or such a value plus or minus a number written in the condition. A comparison that involves a sum, a count,
     * a derived value, a function call, or other arithmetic still feeds the graph, because the clashes found with
     * the comparison are sound, but hidden facts (such as how a balance relates to a total) could still make the branch
     * impossible, so the comparison is not exact.
     */
    fun isExactCompare(c: Compare): Boolean {
        if (isBoolean(c.left) || isBoolean(c.right)) return true
        val l = operandOf(c.left)
        val r = operandOf(c.right)
        if (l != null && r != null && l.kind == r.kind) {
            if (!exactSide(c.left) || !exactSide(c.right)) return false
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

    private fun isStoredScalar(v: Value): Boolean =
        v is Field && !v.derived && v.of is RecordValue && v.type.let { it !is VType.Coll && it.instanceShape() == null }

    private fun exactSide(v: Value): Boolean = when {
        v is Literal -> numericLiteral(v) != null
        v == Now || v == Today -> true
        v is Field -> isStoredScalar(v) && operandOf(v) != null
        v is Arithmetic && (v.op == "+" || v.op == "-") ->
            (numericLiteral(v.right) != null && exactSide(v.left)) || (v.op == "+" && numericLiteral(v.left) != null && exactSide(v.right))
        else -> false
    }

    private companion object {
        val ORDERED = setOf(CompareOp.LT, CompareOp.LE, CompareOp.GT, CompareOp.GE)
    }
}
