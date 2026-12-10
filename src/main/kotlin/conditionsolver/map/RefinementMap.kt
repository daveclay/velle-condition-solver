package conditionsolver.map

import conditionsolver.conditions.Always
import conditionsolver.conditions.Conditions
import conditionsolver.conditions.InRefinement
import conditionsolver.conditions.Not
import conditionsolver.conditions.RecordValue
import conditionsolver.conditions.Subject
import conditionsolver.tableau.ProhibitionUse
import conditionsolver.tableau.SkippedProhibition
import conditionsolver.tableau.Tableau
import conditionsolver.tableau.Verdict

/** What the tableau established about one question: a proof of impossibility, a sketch, or neither. */
enum class Fact { IMPOSSIBLE, SHOWN, NOT_SETTLED }

/**
 * The answer to one question, with the evidence that the report quotes. [prohibitions] holds the numbers of the
 * prohibitions that the proof names, when the answer is a proof that the tableau drew with prohibitions in use.
 */
data class Answer(val fact: Fact, val evidence: String, val prohibitions: List<Int> = emptyList(), val example: String? = null)

/** How two refinements of the same base shape relate, as far as the tableau could settle. */
enum class Relationship(val label: String) {
    SAME("the same records"),
    A_IN_B_STRICTLY("A is always a B, strictly"),
    A_IN_B_POSSIBLY_SAME("A is always a B, possibly the same records"),
    B_IN_A_STRICTLY("B is always an A, strictly"),
    B_IN_A_POSSIBLY_SAME("B is always an A, possibly the same records"),
    SPLIT("split"),
    NEVER_OVERLAP("never overlap"),
    PARTLY_OVERLAP("partly overlap"),
    NOT_SETTLED("not settled");

    /** Whether the relationship says that one refinement is always a case of the other. */
    val isAlways: Boolean get() = this == A_IN_B_STRICTLY || this == A_IN_B_POSSIBLY_SAME || this == B_IN_A_STRICTLY || this == B_IN_A_POSSIBLY_SAME
    val isDisjoint: Boolean get() = this == SPLIT || this == NEVER_OVERLAP
}

/**
 * The four answers for the pair {[a], [b]}, the relationship that the answers prove, and a sentence that
 * describes the relationship. [both] asks for a record in A and B, [aNotB] for a record in A and outside B,
 * [bNotA] for the reverse, and [neither] for a record outside both.
 */
data class PairResult(
    val a: String,
    val b: String,
    val both: Answer,
    val aNotB: Answer,
    val bNotA: Answer,
    val neither: Answer,
    val relationship: Relationship,
    val description: String,
)

/** A group of refinements that are proven to be the same records, shown as one entry of the hierarchy. */
data class HierarchyEntry(val members: List<String>) {
    val label: String get() = members.joinToString(" = ")
    val representative: String get() = members.first()
}

/**
 * The hierarchy of one base shape: each entry points at the entries that it is always a case of, after
 * transitive reduction. [parents] maps the representative of an entry to the representatives of its parents.
 */
data class Hierarchy(val entries: List<HierarchyEntry>, val parents: Map<String, List<String>>) {
    private val byRepresentative = entries.associateBy { it.representative }

    /** The entries that have no parent. */
    val roots: List<HierarchyEntry> get() = entries.filter { parents[it.representative].isNullOrEmpty() }

    fun children(entry: HierarchyEntry): List<HierarchyEntry> =
        entries.filter { entry.representative in parents[it.representative].orEmpty() }

    fun entryOf(refinement: String): HierarchyEntry? = entries.firstOrNull { refinement in it.members }

    /** Whether the hierarchy has a direct edge from the entry holding [sub] to the entry holding [sup]. */
    fun hasEdge(sub: String, sup: String): Boolean {
        val s = entryOf(sub) ?: return false
        val p = entryOf(sup) ?: return false
        return p.representative in parents[s.representative].orEmpty()
    }

    /** Every entry that [entry] is always a case of, directly or through other entries. */
    fun ancestors(entry: HierarchyEntry): Set<HierarchyEntry> {
        val out = linkedSetOf<HierarchyEntry>()
        fun walk(e: HierarchyEntry) {
            for (p in parents[e.representative].orEmpty()) {
                val parent = byRepresentative.getValue(p)
                if (out.add(parent)) walk(parent)
            }
        }
        walk(entry)
        return out
    }
}

/** Everything that the map knows about one base shape. */
data class BaseMap(
    val base: String,
    val refinements: List<String>,
    val empty: List<EmptyRefinement>,
    val pairs: List<PairResult>,
    val hierarchy: Hierarchy,
) {
    fun count(r: Relationship) = pairs.count { it.relationship == r }
    val splits get() = count(Relationship.SPLIT)
    val neverOverlaps get() = count(Relationship.NEVER_OVERLAP)
    val same get() = count(Relationship.SAME)
    val always get() = pairs.count { it.relationship.isAlways }
    val partly get() = count(Relationship.PARTLY_OVERLAP)
    val notSettled get() = count(Relationship.NOT_SETTLED)
}

/** A refinement that no record can be in, with the tableau's explanation and the prohibitions that the explanation names. */
data class EmptyRefinement(val name: String, val explanation: String, val prohibitions: List<Int> = emptyList())

/** A base shape that no record can have at rest, because the prohibitions together forbid every record of the shape. */
data class EmptyShape(val name: String, val explanation: String, val prohibitions: List<Int>)

/**
 * How often the search met a limit while one map was built. [questions] is the number of questions that the tableau
 * answered, [nodeLimitQuestions] the number of questions in which some branch grew past the node limit, and
 * [couldNotTell] the number of questions that ended without an answer.
 */
data class LimitCounts(val questions: Int, val nodeLimitQuestions: Int, val couldNotTell: Int)

/**
 * What the closing step did while one map was built: the questions in which a finished branch read counts or sums ([tried]), the questions that
 * ended in a checked example ([succeeded]), the questions that did not, by reason ([failures]), the members that the examples added to
 * collections ([membersAdded]), the questions that stopped at a cap ([caps]), and the time that those questions took ([millis]).
 */
data class ClosingCounts(
    val tried: Int = 0,
    val succeeded: Int = 0,
    val failures: Map<String, Int> = emptyMap(),
    val membersAdded: Int = 0,
    val caps: Int = 0,
    val millis: Long = 0,
    val exactChecked: Int = 0,
    val exactDisagreements: Int = 0,
    val exactUnchecked: Int = 0,
) {
    val failed: Int get() = failures.values.sum()
}

/** A refinement that the map leaves out because the refinement does not have exactly one base shape. */
data class SkippedRefinement(val name: String, val bases: Set<String>)

/**
 * The map of one spec. [millis] is the time that building the map took. [use] is the setting for prohibitions,
 * [emptyShapes] lists the base shapes that no record can have, [skippedProhibitions] lists the prohibitions that the tableau
 * did not use under the setting, and [limits] counts the questions that met a limit.
 */
data class SpecMap(
    val spec: String,
    val bases: List<BaseMap>,
    val skipped: List<SkippedRefinement>,
    val millis: Long,
    val use: ProhibitionUse = ProhibitionUse.OFF,
    val emptyShapes: List<EmptyShape> = emptyList(),
    val skippedProhibitions: List<SkippedProhibition> = emptyList(),
    val limits: LimitCounts = LimitCounts(0, 0, 0),
    val closing: ClosingCounts = ClosingCounts(),
) {
    val refinementCount get() = bases.sumOf { it.refinements.size + it.empty.size }
    val emptyCount get() = bases.sumOf { it.empty.size }
    val pairCount get() = bases.sumOf { it.pairs.size }
    fun count(r: Relationship) = bases.sumOf { it.count(r) }
    val splits get() = count(Relationship.SPLIT)
    val neverOverlaps get() = count(Relationship.NEVER_OVERLAP)
    val same get() = count(Relationship.SAME)
    val always get() = bases.sumOf { it.always }
    val partly get() = count(Relationship.PARTLY_OVERLAP)
    val notSettled get() = count(Relationship.NOT_SETTLED)
}

/**
 * Builds a map of how the refinements of a spec relate to each other. Every relationship that the map
 * states is proven by the tableau, or shown by one of the tableau's sketches. Everything else is reported as
 * not settled.
 */
object RefinementMap {
    private const val EVIDENCE_LIMIT = 220
    private const val EXAMPLE_LIMIT = 420

    /** Builds the map for [conditions]. [spec] is the name that the reports use for the spec. */
    fun build(conditions: Conditions, spec: String, tableau: Tableau = Tableau(conditions)): SpecMap {
        val started = System.nanoTime()
        val before = tableau.stats.let { LimitCounts(it.questions, it.questionsThatHitTheNodeLimit, it.couldNotTell) }
        val closingBefore = closingCounts(tableau)
        val all = conditions.refinements
        val skipped = all.filter { it.bases.size != 1 }.map { SkippedRefinement(it.name, it.bases) }
        val byBase = all.filter { it.bases.size == 1 }.groupBy { it.bases.single() }
        val bases = byBase.map { (base, refinements) -> buildBase(conditions, tableau, base, refinements.map { it.name }) }
        val emptyShapes = if (tableau.prohibitionUse == ProhibitionUse.OFF) emptyList() else emptyShapes(conditions, tableau)
        val after = tableau.stats
        val limits = LimitCounts(
            after.questions - before.questions,
            after.questionsThatHitTheNodeLimit - before.nodeLimitQuestions,
            after.couldNotTell - before.couldNotTell,
        )
        return SpecMap(
            spec, bases, skipped, (System.nanoTime() - started) / 1_000_000,
            tableau.prohibitionUse, emptyShapes, tableau.skippedProhibitions, limits, closingCounts(tableau) - closingBefore,
        )
    }

    private fun closingCounts(tableau: Tableau): ClosingCounts = tableau.stats.let {
        ClosingCounts(
            it.closingTried, it.closingSucceeded, it.closingFailures.toMap(), it.membersAdded, it.closingCaps, it.closingNanos / 1_000_000,
            it.exactChecked, it.exactDisagreements.size, it.exactUnchecked.size,
        )
    }

    private operator fun ClosingCounts.minus(o: ClosingCounts) = ClosingCounts(
        tried - o.tried, succeeded - o.succeeded,
        failures.mapValues { (k, v) -> v - (o.failures[k] ?: 0) }.filterValues { it != 0 },
        membersAdded - o.membersAdded, caps - o.caps, millis - o.millis,
        exactChecked - o.exactChecked, exactDisagreements - o.exactDisagreements, exactUnchecked - o.exactUnchecked,
    )

    /** The shapes of the spec that cannot have a record at rest: the question is whether one record of the shape can exist at all. */
    private fun emptyShapes(conditions: Conditions, tableau: Tableau): List<EmptyShape> =
        conditions.model.shapes.keys.mapNotNull { name ->
            val verdict = try { tableau.canHold(name, Always) } catch (e: Exception) { return@mapNotNull null }
            (verdict as? Verdict.Contradictory)?.let { EmptyShape(name, shorten(it.explanation.joinToString(" ")), it.prohibitions) }
        }

    private fun buildBase(conditions: Conditions, tableau: Tableau, base: String, names: List<String>): BaseMap {
        val subject = RecordValue(Subject(base))
        fun inside(name: String) = conditions.expanded(InRefinement(subject, name))
        fun outside(name: String) = conditions.expanded(Not(InRefinement(subject, name)))

        val empty = mutableListOf<EmptyRefinement>()
        val live = mutableListOf<String>()
        for (name in names) {
            val verdict = tableau.canHold(base, inside(name))
            if (verdict is Verdict.Contradictory) empty += EmptyRefinement(name, shorten(verdict.explanation.joinToString(" ")), verdict.prohibitions)
            else live += name
        }
        val pairs = mutableListOf<PairResult>()
        for (i in live.indices) for (j in i + 1 until live.size) {
            val a = live[i]
            val b = live[j]
            val both = answer(tableau.canAllHold(base, listOf(inside(a), inside(b))))
            val aNotB = answer(tableau.canAllHold(base, listOf(inside(a), outside(b))))
            val bNotA = answer(tableau.canAllHold(base, listOf(inside(b), outside(a))))
            val neither = answer(tableau.canAllHold(base, listOf(outside(a), outside(b))))
            pairs += classify(a, b, both, aNotB, bNotA, neither)
        }
        return BaseMap(base, live, empty, pairs, buildHierarchy(live, pairs))
    }

    private fun answer(v: Verdict): Answer = when (v) {
        is Verdict.Contradictory -> Answer(Fact.IMPOSSIBLE, shorten(v.explanation.joinToString(" ")), v.prohibitions)
        is Verdict.Possible -> Answer(
            Fact.SHOWN,
            "${if (v.sketch.example != null) "a checked example" else "a sketch"} of ${recordsWord(v.sketch.nodes.size)} (${v.sketch.nodes.joinToString(", ") { it.shape }})",
            example = v.sketch.example?.let { shorten(it.toString().lines().joinToString("; "), EXAMPLE_LIMIT) },
        )
        is Verdict.NoClashFound -> Answer(Fact.NOT_SETTLED, "no clash found, but the tableau did not reason about: ${shorten(v.opaque.joinToString("; "))}")
        is Verdict.CouldNotTell -> Answer(Fact.NOT_SETTLED, "the tableau could not tell: ${v.why}")
    }

    private fun article(word: String) = if (word.first().lowercaseChar() in "aeiou") "an" else "a"

    private fun recordsWord(n: Int) = if (n == 1) "1 record" else "$n records"

    internal fun shorten(text: String, limit: Int = EVIDENCE_LIMIT): String {
        val flat = text.replace(Regex("\\s+"), " ").trim()
        return if (flat.length <= limit) flat else flat.take(limit - 3).trimEnd() + "..."
    }

    /** Applies the classification rules, in order, to the four answers for the pair {[a], [b]}. */
    internal fun classify(a: String, b: String, both: Answer, aNotB: Answer, bNotA: Answer, neither: Answer): PairResult {
        fun impossible(x: Answer) = x.fact == Fact.IMPOSSIBLE
        fun shown(x: Answer) = x.fact == Fact.SHOWN
        val relationship: Relationship
        val description: String
        when {
            impossible(aNotB) && impossible(bNotA) -> {
                relationship = Relationship.SAME
                description = "$a and $b are the same records."
            }
            impossible(aNotB) -> {
                relationship = if (shown(bNotA)) Relationship.A_IN_B_STRICTLY else Relationship.A_IN_B_POSSIBLY_SAME
                description = alwaysSentence(a, b, shown(bNotA))
            }
            impossible(bNotA) -> {
                relationship = if (shown(aNotB)) Relationship.B_IN_A_STRICTLY else Relationship.B_IN_A_POSSIBLY_SAME
                description = alwaysSentence(b, a, shown(aNotB))
            }
            impossible(both) -> {
                relationship = if (impossible(neither)) Relationship.SPLIT else Relationship.NEVER_OVERLAP
                description = if (impossible(neither)) "$a and $b split the records between them: every record is in exactly one of the two."
                else "$a and $b never overlap."
            }
            shown(both) && shown(aNotB) && shown(bNotA) -> {
                relationship = Relationship.PARTLY_OVERLAP
                description = "$a and $b partly overlap."
            }
            else -> {
                relationship = Relationship.NOT_SETTLED
                description = "Not settled: " + listOf(
                    factSentence(both, "$a and $b can overlap, as shown", "$a and $b never overlap, as proven", "whether $a and $b can overlap is not settled"),
                    factSentence(aNotB, "$a can be outside $b, as shown", "$a is always ${article(b)} $b, as proven", "whether $a is always ${article(b)} $b is not settled"),
                    factSentence(bNotA, "$b can be outside $a, as shown", "$b is always ${article(a)} $a, as proven", "whether $b is always ${article(a)} $a is not settled"),
                    factSentence(neither, "a record can be in neither, as shown", "every record is in $a or $b, as proven", "whether a record can be in neither is not settled"),
                ).joinToString("; ") + "."
            }
        }
        return PairResult(a, b, both, aNotB, bNotA, neither, relationship, description)
    }

    private fun alwaysSentence(sub: String, sup: String, strictly: Boolean): String {
        return if (strictly) "$sub is always ${article(sup)} $sup, and strictly so: some $sup is not ${article(sub)} $sub."
        else "$sub is always ${article(sup)} $sup, and the two are possibly the same records, because the tableau did not settle whether ${article(sup)} $sup can be outside $sub."
    }

    private fun factSentence(answer: Answer, shown: String, impossible: String, notSettled: String) = when (answer.fact) {
        Fact.SHOWN -> shown
        Fact.IMPOSSIBLE -> impossible
        Fact.NOT_SETTLED -> notSettled
    }

    /**
     * Builds the hierarchy from the proven "always a" relation. Refinements that are the same records share one
     * entry. A direct edge from one entry to another is dropped when a longer chain of edges leads from the first
     * entry to the second (transitive reduction).
     */
    internal fun buildHierarchy(names: List<String>, pairs: List<PairResult>): Hierarchy {
        // Group the refinements that are proven to be the same records.
        val group = names.associateWithTo(linkedMapOf()) { it }.toMutableMap()
        fun find(x: String): String { var r = x; while (group.getValue(r) != r) r = group.getValue(r); return r }
        for (p in pairs.filter { it.relationship == Relationship.SAME }) group[find(p.b)] = find(p.a)
        val entries = names.groupBy { find(it) }.values.map { HierarchyEntry(it) }
        val rep = entries.flatMap { e -> e.members.map { it to e.representative } }.toMap()

        // The proven edges between entries: sub -> sup.
        val edges = linkedMapOf<String, MutableSet<String>>()
        for (p in pairs) {
            val (sub, sup) = when (p.relationship) {
                Relationship.A_IN_B_STRICTLY, Relationship.A_IN_B_POSSIBLY_SAME -> p.a to p.b
                Relationship.B_IN_A_STRICTLY, Relationship.B_IN_A_POSSIBLY_SAME -> p.b to p.a
                else -> continue
            }
            val s = rep.getValue(sub)
            val t = rep.getValue(sup)
            if (s != t) edges.getOrPut(s) { linkedSetOf() }.add(t)
        }
        fun reachable(from: String, avoidDirectTo: String): Boolean {
            // Is there a path from `from` to `avoidDirectTo` that starts with some other edge?
            val seen = mutableSetOf<String>()
            val stack = ArrayDeque(edges[from].orEmpty().filter { it != avoidDirectTo })
            while (stack.isNotEmpty()) {
                val n = stack.removeLast()
                if (n == avoidDirectTo) return true
                if (seen.add(n)) stack.addAll(edges[n].orEmpty())
            }
            return false
        }
        val parents = entries.associate { e ->
            e.representative to edges[e.representative].orEmpty().filter { !reachable(e.representative, it) }
        }
        return Hierarchy(entries, parents)
    }
}
