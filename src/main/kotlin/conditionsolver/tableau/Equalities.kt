package conditionsolver.tableau

import conditionsolver.conditions.Compare
import conditionsolver.conditions.CompareOp
import conditionsolver.conditions.Field
import conditionsolver.conditions.Literal
import conditionsolver.conditions.Not
import conditionsolver.conditions.Value
import velle.VType

/*
 * Exact reasoning about equality between values that have no order: texts, the words of an enumerated type, and booleans.
 *
 * The linear reasoning (see ValueAnalysis.kt) reads numbers, dates, and durations. A comparison of two texts says nothing to
 * the linear reasoning, so this file reads the comparisons that the linear reasoning leaves alone. Each value that such a
 * comparison names is a term: a stored field, or a literal written in the condition. The branch holds the comparisons as
 * equalities and disequalities between terms. The equalities join terms into classes (a union-find), and a clash is one of:
 *
 * - one class holds two different literals;
 * - a disequality joins two terms of one class;
 * - a class holds a literal that is not one of the words of its enumerated type;
 * - the classes that must differ need more different words than the type has (the two booleans, or the few words of an enumeration).
 *
 * When no clash exists, the reasoning also picks one value for every class that has a literal or only a few possible words,
 * so that the example builder can write an example that meets every comparison.
 */

/** The two families of value that a comparison cannot mix: a boolean is never equal to a text. */
private enum class TermKind { BOOLEAN, TEXTUAL }

/** The reason that a set of comparisons cannot hold together, kept apart from the sentence so that the set can be made smaller first. */
private sealed interface Conflict {
    val facts: List<EqualityFact>

    /** Two different literals would be the same value. */
    class Literals(override val facts: List<EqualityFact>, val a: Value, val b: Value) : Conflict

    /** A disequality joins two terms that the equalities make the same value. */
    class Same(override val facts: List<EqualityFact>, val a: Value, val b: Value) : Conflict

    /** A literal that is not a word of the enumerated type of a field. */
    class NotAWord(override val facts: List<EqualityFact>, val literal: Value, val words: List<String>) : Conflict

    /** More classes must differ from each other than the type has words. */
    class TooFewWords(override val facts: List<EqualityFact>, val words: List<String>, val boolean: Boolean) : Conflict
}

/**
 * One comparison of the branch between two terms. A disequality is [hard] when both sides are certainly present, because
 * `!=` holds on an absent value, so only a hard disequality can clash. An equality is kept only when one side is certainly present.
 */
internal class EqualityFact(val entry: Entry, val equal: Boolean, val left: Value, val right: Value, val hard: Boolean)

/** What the reasoning found out about the branch: a clash, or the values that meet every comparison. */
private class EqualityResult(
    val conflict: Conflict?,
    /** Set when the comparisons clash only if an optional value that is not certainly present is present, or when the search for values gave up. */
    val limitation: String?,
    val words: Map<Value, String>,
    val classes: Map<Value, Value>,
)

internal class EqualityReasoning(
    private val b: Branch,
    entries: List<Entry>,
    private val isPresent: (Value) -> Boolean,
) {
    private val facts: List<EqualityFact> = entries.mapNotNull { factOf(it) }

    private val result: EqualityResult by lazy { solve() }

    // ── Reading the comparisons ─────────────────────────────────────────────

    /** The term that a value stands for, or null when the value is not a text, a word of an enumeration, or a boolean that this reasoning reads. */
    private fun termOf(v: Value): Value? {
        val p = plainValue(v)
        return when {
            p is Literal && (p.kind == "text" || p.kind == "boolean") -> p
            p is Field && isStoredScalar(p) && kindOf(p.type) == null && scalarKind(p.type) != null -> p
            else -> null
        }
    }

    private fun scalarKind(type: VType): TermKind? = when (if (type is VType.Optional) type.inner else type) {
        VType.Bool -> TermKind.BOOLEAN
        VType.Text, VType.UuidT, VType.BytesT, is VType.Ext -> TermKind.TEXTUAL
        else -> null
    }

    private fun kindOfTerm(t: Value): TermKind = when (t) {
        is Literal -> if (t.kind == "boolean") TermKind.BOOLEAN else TermKind.TEXTUAL
        is Field -> scalarKind(t.type) ?: TermKind.TEXTUAL
        else -> TermKind.TEXTUAL
    }

    /** The comparison of an entry, read as an equality or a disequality between two terms of one kind, or null when the entry is not one. */
    private fun factOf(e: Entry): EqualityFact? {
        val c = e.cond
        val compare = (if (c is Not) c.inner else c) as? Compare ?: return null
        if (compare.op != CompareOp.EQ && compare.op != CompareOp.NE) return null
        // A comparison under `not` is the opposite comparison once both sides are certainly present, because then neither side can be absent.
        if (c is Not && !(isPresent(compare.left) && isPresent(compare.right))) return null
        val op = if (c is Not) compare.op.negated() else compare.op
        val l = termOf(compare.left) ?: return null
        val r = termOf(compare.right) ?: return null
        if (kindOfTerm(l) != kindOfTerm(r)) return null
        val both = isPresent(compare.left) && isPresent(compare.right)
        return when (op) {
            // Two values that might both be absent can be equal to each other, so only a present side links them.
            CompareOp.EQ -> if (isPresent(compare.left) || isPresent(compare.right)) EqualityFact(e, true, l, r, true) else null
            else -> EqualityFact(e, false, l, r, both)
        }
    }

    /**
     * Whether the tableau reasons exactly about the comparison [c], and null when this reasoning does not read the comparison.
     * [negated] says that the comparison sits under a `not`.
     */
    fun exactness(c: Compare, negated: Boolean): Boolean? {
        if (c.op != CompareOp.EQ && c.op != CompareOp.NE) return null
        val l = termOf(c.left) ?: return null
        val r = termOf(c.right) ?: return null
        if (kindOfTerm(l) != kindOfTerm(r)) return null
        val left = isPresent(c.left)
        val right = isPresent(c.right)
        if (negated) return left && right
        return if (c.op == CompareOp.EQ) left || right else l is Literal || r is Literal || (left && right)
    }

    // ── The answers ─────────────────────────────────────────────────────────

    /** Throws a [Clash] when the comparisons cannot hold together. */
    fun check() {
        result.conflict?.let { throw Clash(listOf(sentence(it))) }
    }

    /** A reason why the branch cannot be called possible although no clash was found, or null. */
    val limitation: String? get() = result.limitation

    /** The value that each term must have, for the terms in a class that holds a literal or has few possible words. A boolean is the word `true` or `false`. */
    fun words(): Map<Value, String> = result.words

    /** The first term of the class of each term, so that two terms with one value share one entry. */
    fun classes(): Map<Value, Value> = result.classes

    // ── Solving ─────────────────────────────────────────────────────────────

    private fun solve(): EqualityResult {
        val hard = facts.filter { it.equal || it.hard }
        analyse(hard, false).let { (conflict, _) ->
            if (conflict != null) return EqualityResult(minimise(conflict, false), null, emptyMap(), emptyMap())
        }
        val (conflict, found) = analyse(facts, true)
        if (conflict != null) {
            return EqualityResult(
                null,
                "the texts that must differ cannot all be given different values if every optional value that a comparison names is present",
                emptyMap(), emptyMap(),
            )
        }
        if (found == null) return EqualityResult(null, "the search for values of the texts and words gave up", emptyMap(), emptyMap())
        return EqualityResult(null, null, found.words, found.classes)
    }

    /** Drops each comparison in turn and keeps the drop when the rest still clash, so that the explanation names few comparisons. */
    private fun minimise(first: Conflict, soft: Boolean): Conflict {
        var current = first
        for (fact in first.facts) {
            if (fact !in current.facts) continue
            val rest = current.facts - fact
            analyse(rest, soft).first?.let { current = it }
        }
        return current
    }

    private class Found(val words: Map<Value, String>, val classes: Map<Value, Value>)

    /**
     * Joins the terms of the equalities into classes and looks for a clash. When there is none, picks a word for every class that
     * has a literal or has only a few possible words. A disequality counts only when it is hard, or when [soft] is true.
     * The second part of the answer is null when the search for words gave up.
     */
    private fun analyse(given: List<EqualityFact>, soft: Boolean): Pair<Conflict?, Found?> {
        val parent = HashMap<Value, Value>()
        fun find(t: Value): Value { var x = t; while (true) x = parent[x] ?: return x }
        val adjacent = HashMap<Value, MutableList<Pair<Value, EqualityFact>>>()
        val terms = LinkedHashSet<Value>()
        for (f in given) {
            terms += f.left; terms += f.right
            if (!f.equal) continue
            adjacent.getOrPut(f.left) { ArrayList() }.add(f.right to f)
            adjacent.getOrPut(f.right) { ArrayList() }.add(f.left to f)
            val a = find(f.left)
            val c = find(f.right)
            if (a != c) parent[c] = a
        }

        /** The equalities that join two terms of one class, along a shortest chain. */
        fun path(from: Value, to: Value): List<EqualityFact> {
            val before = HashMap<Value, Pair<Value, EqualityFact>?>()
            before[from] = null
            val queue = ArrayDeque(listOf(from))
            while (queue.isNotEmpty()) {
                val x = queue.removeFirst()
                if (x == to) break
                for ((y, f) in adjacent[x].orEmpty()) if (y !in before) { before[y] = x to f; queue.addLast(y) }
            }
            val chain = ArrayList<EqualityFact>()
            var at: Value = to
            while (true) { val step = before[at] ?: break; chain += step.second; at = step.first }
            return chain.reversed()
        }

        val classes = LinkedHashMap<Value, MutableList<Value>>()
        for (t in terms) classes.getOrPut(find(t)) { ArrayList() }.add(t)

        // One class holds two different literals.
        val literalOf = HashMap<Value, Literal>()
        for ((rep, members) in classes) {
            val literals = members.filterIsInstance<Literal>()
            val first = literals.firstOrNull() ?: continue
            literalOf[rep] = first
            literals.firstOrNull { it.text != first.text }?.let { other ->
                return Conflict.Literals(path(first, other), first, other) to null
            }
        }
        // A literal that is not a word of the enumeration that the class belongs to.
        val domainOf = HashMap<Value, List<String>>()
        for ((rep, members) in classes) {
            val field = members.filterIsInstance<Field>().firstOrNull() ?: continue
            val words = when (scalarKind(field.type)) {
                TermKind.BOOLEAN -> listOf("false", "true")
                else -> b.wordsOf(field.type)
            } ?: continue
            domainOf[rep] = words
            val literal = literalOf[rep] ?: continue
            if (literal.text !in words) return Conflict.NotAWord(path(field, literal), literal, words) to null
        }
        // A disequality between two terms of one class.
        val unequal = given.filter { !it.equal && (it.hard || soft) }
        for (f in unequal) {
            if (find(f.left) == find(f.right)) return Conflict.Same(path(f.left, f.right) + f, f.left, f.right) to null
        }
        // The classes that must differ need different words.
        val neighbours = HashMap<Value, MutableSet<Value>>()
        for (f in unequal) {
            neighbours.getOrPut(find(f.left)) { HashSet() }.add(find(f.right))
            neighbours.getOrPut(find(f.right)) { HashSet() }.add(find(f.left))
        }
        val chosen = HashMap<Value, String>()
        for ((rep, literal) in literalOf) chosen[rep] = literal.text
        // A class with a word list and no literal needs a word that differs from the words of its neighbours.
        val variables = domainOf.keys.filter { it !in literalOf }.sortedBy { r ->
            domainOf.getValue(r).size - (neighbours[r]?.size ?: 0)
        }
        var steps = 0
        var gaveUp = false
        fun assign(i: Int): Boolean {
            if (i == variables.size) return true
            if (++steps > SEARCH_LIMIT) { gaveUp = true; return false }
            val v = variables[i]
            for (word in domainOf.getValue(v)) {
                if (neighbours[v].orEmpty().any { chosen[it] == word }) continue
                chosen[v] = word
                if (assign(i + 1)) return true
                if (gaveUp) return false
            }
            chosen.remove(v)
            return false
        }
        if (!assign(0)) {
            if (gaveUp) return null to null
            val size = variables.firstOrNull()?.let { domainOf.getValue(it) } ?: emptyList()
            val boolean = variables.all { r -> classes.getValue(r).any { it is Field && scalarKind(it.type) == TermKind.BOOLEAN } }
            return Conflict.TooFewWords(given, size, boolean) to null
        }
        val words = LinkedHashMap<Value, String>()
        val representative = LinkedHashMap<Value, Value>()
        for ((rep, members) in classes) {
            for (t in members) {
                representative[t] = rep
                chosen[rep]?.let { words[t] = it }
            }
        }
        return null to Found(words, representative)
    }

    // ── Explaining a clash ──────────────────────────────────────────────────

    private fun sentence(c: Conflict): String {
        val said = names(c.facts.map { it.entry }.distinct().map { "${b.say(it.cond)}${b.tail(it)}" })
        val because = when (c) {
            is Conflict.Literals -> "the comparisons would make ${b.say(c.a)} and ${b.say(c.b)} the same value, and they are different values"
            is Conflict.Same -> "the equalities make ${b.say(c.a)} and ${b.say(c.b)} the same value, and a != needs its two sides to differ"
            is Conflict.NotAWord -> "${b.say(c.literal)} is not one of the words of the type of the field (${c.words.joinToString(", ") { "\"$it\"" }})"
            is Conflict.TooFewWords ->
                if (c.boolean) "the values that must differ from each other are more than the two values that a boolean has"
                else "the values that must differ from each other are more than the ${c.words.size} words of the type (${c.words.joinToString(", ") { "\"$it\"" }})"
        }
        return if (c.facts.size == 1) "$said cannot hold, because $because." else "$said cannot hold together, because $because."
    }

    private fun names(parts: List<String>): String = when (parts.size) {
        1 -> parts[0]
        2 -> "${parts[0]} and ${parts[1]}"
        else -> parts.dropLast(1).joinToString(", ") + ", and " + parts.last()
    }

    private companion object {
        /** The most choices of a word that the search makes before the search gives up. */
        const val SEARCH_LIMIT = 100_000
    }
}
