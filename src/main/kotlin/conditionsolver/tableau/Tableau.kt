package conditionsolver.tableau

import conditionsolver.conditions.AllOf
import conditionsolver.conditions.And
import conditionsolver.conditions.AtLeast
import conditionsolver.conditions.AtMost
import conditionsolver.conditions.Collection
import conditionsolver.conditions.Compare
import conditionsolver.conditions.Condition
import conditionsolver.conditions.Conditions
import conditionsolver.conditions.Defined
import conditionsolver.conditions.DerivedHolds
import conditionsolver.conditions.Field
import conditionsolver.conditions.Present
import conditionsolver.conditions.InRefinement
import conditionsolver.conditions.Literal
import conditionsolver.conditions.CompareOp
import conditionsolver.conditions.Not
import conditionsolver.conditions.Or
import conditionsolver.conditions.Placeholder
import conditionsolver.conditions.RecordValue
import conditionsolver.conditions.Related
import conditionsolver.conditions.negate

/**
 * The two readings of a membership test on an absent record, as described in TODO.md.
 */
enum class AbsentMembership {
    /** Reading 1: an absent record is in no refinement, so `x is R` is false and `not (x is R)` is true. */
    NOT_IN_ANY,

    /** Reading 2: a membership test on an absent record fails whichever way the test is written. */
    FAILS_EITHER_WAY,
}

/**
 * Decides whether a condition can hold, by trying to sketch a small world of placeholder records that meets
 * the condition. The tableau never chooses a real field value. When every attempt runs into a clash, the
 * condition is contradictory, and the tableau says why.
 *
 * The caller passes expanded conditions, as returned by [Conditions.expanded].
 *
 * A field that holds a required record, such as `this.invoice`, always leads to a record. A field that holds an
 * optional record may be absent, so the first time a condition reads the field the tableau splits the branch into
 * a case where the field is present and a case where the field is absent. A record that is absent is in no
 * refinement, and a collection that belongs to an absent record is empty. The parameter [absentMembership] chooses
 * what a membership test means for an absent record. Nothing else depends on the choice.
 */
class Tableau(
    private val conditions: Conditions,
    private val nodeLimit: Int = 200,
    private val absentMembership: AbsentMembership = AbsentMembership.NOT_IN_ANY,
) {

    /** Can one record of [subjectShape] meet every one of [parts] (each written over `this`)? */
    fun canAllHold(subjectShape: String, parts: List<Condition>): Verdict =
        Search(conditions, nodeLimit, absentMembership).run(subjectShape, parts)

    fun canHold(subjectShape: String, condition: Condition): Verdict = canAllHold(subjectShape, listOf(condition))
}

private class GiveUp(why: String) : RuntimeException(why, null, false, false)

/** One alternative of a branching rule: a change to make to a copy of the branch. */
private typealias Alternative = (Branch) -> Unit

/** One run of the search for one question. The run keeps the clash of the last branch that closed. */
private class Search(private val conditions: Conditions, private val nodeLimit: Int, private val reading: AbsentMembership) {
    private var lastClash: Clash? = null
    private var limit: String? = null
    private var branches = 0

    fun run(subjectShape: String, parts: List<Condition>): Verdict {
        val start = Branch(conditions, nodeLimit, subjectShape, reading)
        val found = try {
            explore(start) { b ->
                parts.forEachIndexed { i, part ->
                    b.add(b.root.id, b.ground(part, b.root), "part ${i + 1}", emptyList(), i + 1)
                }
            }
        } catch (g: GiveUp) {
            return Verdict.CouldNotTell(g.message ?: "gave up")
        }
        if (found != null) return finish(found)
        limit?.let { return Verdict.CouldNotTell(it) }
        return Verdict.Contradictory(lastClash?.sentences ?: listOf("No branch could be built."))
    }

    // ── The search ──────────────────────────────────────────────────────────

    /** The outcome of one change to a copy of a branch. */
    private sealed interface Step
    private class Done(val branch: Branch) : Step
    private class Needs(val field: Field, val branch: Branch) : Step
    private data object Failed : Step

    /**
     * Applies [action] to a copy of [b]. A clash or the node limit closes the copy, and the function remembers the
     * reason. When the action reads an optional record field that the branch has not yet decided, the result says which field.
     */
    private fun tryStep(b: Branch, action: (Branch) -> Unit): Step {
        val copy = b.copy()
        return try {
            action(copy)
            Done(copy)
        } catch (n: NeedsPresence) {
            Needs(n.field, copy)
        } catch (c: Clash) {
            lastClash = c
            Failed
        } catch (l: LimitReached) {
            limit = l.message
            Failed
        }
    }

    /**
     * Splits [b] into the case where the optional field is present and the case where the field is absent, and runs
     * [next] on each case in turn. Returns the first finished branch. The branch to split is the copy in which the rule
     * stopped, because the rule may have made the node that owns the field. Every rule is written so that the rule can
     * be run again on that copy and carry on where the rule stopped.
     */
    private fun split(b: Branch, field: Field, next: (Branch) -> Branch?): Branch? {
        for (present in listOf(true, false)) {
            val case = b.copy()
            try {
                case.decide(field, present)
            } catch (c: Clash) {
                lastClash = c
                continue
            } catch (l: LimitReached) {
                limit = l.message
                continue
            }
            next(case)?.let { return it }
        }
        return null
    }

    /** Applies [action] to [b], splitting on optional fields as needed, and searches on from each result. */
    private fun explore(b: Branch, action: (Branch) -> Unit): Branch? = when (val step = tryStep(b, action)) {
        is Done -> search(step.branch)
        is Needs -> split(step.branch, step.field) { explore(it, action) }
        Failed -> null
    }

    /** Applies rules to [start] until a branch is finished or closed. Returns the finished branch, or null when every alternative clashes. */
    private fun search(start: Branch): Branch? {
        if (++branches > MAX_BRANCHES) throw GiveUp("more than $MAX_BRANCHES branches were tried")
        var b = start
        while (true) {
            // Rules that have no alternatives, in the order that the entries were added.
            val next = b.entries().firstOrNull { (node, e) -> !b.isDone(e) && runsWithoutChoice(b, node, e.cond) }
            if (next != null) {
                val (node, e) = next
                val action = { c: Branch -> c.markDone(e); apply(c, node, e) }
                when (val step = tryStep(b, action)) {
                    is Done -> b = step.branch
                    is Needs -> return split(step.branch, step.field) { explore(it, action) }
                    Failed -> return null
                }
                continue
            }
            var changed = false
            val zero = { c: Branch -> changed = applyAtMostZero(c) }
            when (val step = tryStep(b, zero)) {
                is Done -> { b = step.branch; if (changed) continue }
                is Needs -> return split(step.branch, step.field) { explore(it, zero) }
                Failed -> return null
            }
            // Rules with alternatives.
            var choice: List<Alternative>? = null
            when (val step = tryStep(b) { c -> choice = orChoice(c) ?: atMostChoice(c) }) {
                is Done -> b = step.branch
                is Needs -> return split(step.branch, step.field) { search(it) }
                Failed -> return null
            }
            val alternatives = choice ?: run {
                // The branch is saturated. Before the branch counts as finished, the comparisons in the branch must be able to hold together.
                try {
                    ValueAnalysis(b).check()
                } catch (c: Clash) {
                    lastClash = c
                    return null
                }
                return b
            }
            for (alternative in alternatives) explore(b, alternative)?.let { return it }
            return null
        }
    }

    private fun runsWithoutChoice(b: Branch, node: Int, c: Condition): Boolean = when {
        c is And || c is Defined || c is DerivedHolds || c is AtLeast -> true
        c is Not && (c.inner is Defined || c.inner is DerivedHolds) -> true
        c is Or -> c.parts.any { b.holds(node, it) }
        else -> false
    }

    private fun apply(b: Branch, node: Int, e: Entry) {
        when (val c = e.cond) {
            is And -> c.parts.forEach { b.add(node, it, "and", listOf(e)) }
            is Defined -> defined(b, node, e, c.record, c.name, c.definition, holds = true)
            is DerivedHolds -> derivedHolds(b, node, e, c, holds = true)
            is Not -> when (val inner = c.inner) {
                is Defined -> defined(b, node, e, inner.record, inner.name, inner.definition, holds = false)
                is DerivedHolds -> derivedHolds(b, node, e, inner, holds = false)
                else -> {}
            }
            is AtLeast -> atLeast(b, node, e, c)
            else -> {} // An Or that one of its own parts already satisfies needs no work.
        }
    }

    // ── Rules without a choice ──────────────────────────────────────────────

    /**
     * Rule for a refinement name together with its definition. When the record is in the refinement, the
     * tableau adds the fact "the record is in the refinement" and the definition to the record's label. When the
     * record is not in the refinement, the tableau adds the opposite fact and the negation of the definition.
     */
    private fun defined(b: Branch, node: Int, e: Entry, record: conditionsolver.conditions.Value, name: String, definition: Condition, holds: Boolean) {
        val named = b.canonicalValue(record, create = true)
        if (b.isAbsentRecord(named)) {
            // A requirement to be in a refinement clashes for an absent record. A requirement not to be in one is met
            // under reading 1 and clashes under reading 2.
            val article = if (name.first() in "AEIOUaeiou") "an" else "a"
            if (holds) throw b.absentClash("must be $article $name", named, e)
            if (b.failsEitherWay) throw b.absentClash("must not be $article $name", named, e)
            return
        }
        val at = (named as? RecordValue)?.record?.let { (it as? Placeholder)?.id } ?: node
        val atom = InRefinement(named, name)
        if (holds) {
            b.add(at, atom, "the name $name", listOf(e))
            b.add(at, definition, "the definition of $name", listOf(e))
        } else {
            b.add(at, Not(atom), "the name $name", listOf(e))
            b.add(at, negate(definition), "the negation of the definition of $name", listOf(e))
        }
    }

    /**
     * Rule for a boolean derived property. The tableau stores the property as a comparison with `true` (or with
     * `false` when the property does not hold), and adds the definition (or the negation of the definition).
     */
    private fun derivedHolds(b: Branch, node: Int, e: Entry, c: DerivedHolds, holds: Boolean) {
        val field = c.field.name
        val owner = b.canonicalValue(c.field.of, create = true)
        if (b.isAbsentRecord(owner)) {
            // The property of an absent record has no value, so the property cannot hold. That the property is false
            // is not certain either, so the tableau keeps the comparison as an atom that it does not reason about.
            if (holds) throw b.absentClash("must have the property $field", owner, e)
            if (b.failsEitherWay) throw b.absentClash("must not have the property $field", owner, e)
            b.add(node, Compare(CompareOp.EQ, c.field, Literal("boolean", "false")), "the derived property $field", listOf(e))
            return
        }
        val atom = Compare(CompareOp.EQ, c.field, Literal("boolean", holds.toString()))
        b.add(node, atom, "the derived property $field", listOf(e))
        b.add(node, if (holds) c.definition else negate(c.definition), "the ${if (holds) "" else "negation of the "}definition of $field", listOf(e))
    }

    /**
     * Rule for "at least n records in a collection". When n records that meet the `where` and are known to
     * be different already exist, nothing happens. Otherwise the tableau creates n new nodes, marks them as
     * different from each other, links each one into the collection, and gives each one the `where`.
     */
    private fun atLeast(b: Branch, node: Int, e: Entry, c: AtLeast) {
        val coll = b.resolveSource(c.collection, create = true) ?: run {
            if (b.isAbsentSource(c.collection)) {
                val from = (c.collection.source as Related).from
                throw b.absentClash("must have at least ${c.n} ${c.collection.elementShape} records related to it", b.canonicalValue(from, create = false), e)
            }
            return
        }
        if (c.n > nodeLimit) throw LimitReached("a condition needs ${c.n} records, more than the limit of $nodeLimit nodes")
        val n = c.n.toInt()
        // When the rule is run again after a case split, the nodes that the first run made are used again.
        val fresh = b.madeFor(e) ?: run {
            val meeting = b.members(coll).filter { b.meets(coll, it) }
            if (b.hasDistinctSet(meeting, n)) return
            val owner = ownerOf(b, coll)
            val described = if (owner != null) "${coll.elementShape} of ${b.nameOf(owner)}" else coll.elementShape
            val made = (1..n).map { b.newNode(coll.elementShape, described, e) }
            for (y in made) b.link(coll, y)
            for (i in made.indices) for (j in i + 1 until made.size) b.markDistinct(made[i], made[j])
            b.recordMade(e, made)
            made
        }
        for (y in fresh) b.instantiate(coll, y)?.let { b.add(y, it, "at least", listOf(e)) }
    }

    private fun ownerOf(b: Branch, coll: Collection): Placeholder? =
        ((coll.source as? Related)?.from as? RecordValue)?.record as? Placeholder

    /**
     * Rule for "at most 0 records in a collection". Every node that is in the collection must fail the `where`, so
     * the tableau adds the negation of the `where` to each one. When the collection has no `where`, any member is a clash.
     * The tableau runs the rule again after every change, so a node that joins the collection later is also caught.
     * Returns true when the rule changed a label.
     */
    private fun applyAtMostZero(b: Branch): Boolean {
        var changed = false
        for ((_, e) in b.entries()) {
            val c = e.cond as? AtMost ?: continue
            if (c.n != 0L) continue
            val coll = b.resolveSource(c.collection, create = true) ?: continue
            for (y in b.members(coll)) {
                val where = b.instantiate(coll, y)
                if (where == null) {
                    val made = b.creatorOf(y)
                    throw b.clash(
                        "${noneOf(b, coll)}${b.tail(e)}, but ${b.nodes.getValue(y).name} is required${made?.let { b.tail(it) } ?: ""}.",
                    )
                }
                if (b.add(y, negate(where), "at most 0", listOf(e))) changed = true
            }
        }
        return changed
    }

    private fun noneOf(b: Branch, coll: Collection): String {
        val owner = ownerOf(b, coll)
        val what = coll.elementShape
        return if (owner != null) "${b.nameOf(owner)} must have no $what records related to it" else "no $what may exist"
    }

    // ── Rules with a choice ─────────────────────────────────────────────────

    /** Rule for "any of": the tableau tries each part in turn, one branch for each part. */
    private fun orChoice(b: Branch): List<Alternative>? {
        val (node, e) = b.entries().firstOrNull { (_, e) -> e.cond is Or && !b.isDone(e) } ?: return null
        val or = e.cond as Or
        return or.parts.map { part ->
            { next: Branch ->
                next.markDone(e)
                next.add(node, part, "or", listOf(e))
                Unit
            }
        }
    }

    /**
     * Rule for "at most n records in a collection", for n of 1 or more. For each node in the collection, the tableau
     * first decides whether the node meets the `where`, with one branch for each answer. When more than n nodes
     * meet the `where`, there is a clash if n + 1 of them are known to be different records. Otherwise the tableau
     * tries merging two nodes that are not known to be different, one branch for each such pair.
     */
    private fun atMostChoice(b: Branch): List<Alternative>? {
        for ((_, e) in b.entries()) {
            val c = e.cond as? AtMost ?: continue
            if (c.n == 0L) continue
            val coll = b.resolveSource(c.collection, create = true) ?: continue
            val members = b.members(coll)
            for (y in members) {
                val where = b.instantiate(coll, y) ?: continue
                val not = negate(where)
                if (!b.holds(y, where) && !b.holds(y, not)) {
                    return listOf(
                        { next: Branch -> next.add(y, where, "at most", listOf(e)); Unit },
                        { next: Branch -> next.add(y, not, "at most", listOf(e)); Unit },
                    )
                }
            }
            val meeting = members.filter { b.meets(coll, it) }
            if (meeting.size <= c.n) continue
            val n = c.n.toInt()
            if (b.hasDistinctSet(meeting, n + 1)) {
                val names = meeting.joinToString(", ") { b.nodes.getValue(it).name }
                throw b.clash(
                    "At most $n ${coll.elementShape} records may be related${ownerOf(b, coll)?.let { " to ${b.nameOf(it)}" } ?: ""}${b.tail(e)}, " +
                        "but these are different records that all meet the condition: $names.",
                )
            }
            val pairs = buildList {
                for (i in meeting.indices) for (j in i + 1 until meeting.size) if (!b.isDistinct(meeting[i], meeting[j])) add(meeting[i] to meeting[j])
            }
            return pairs.map { (p, q) -> { next: Branch -> next.merge(p, q) } }
        }
        return null
    }

    // ── The answer ──────────────────────────────────────────────────────────

    private fun finish(b: Branch): Verdict {
        val values = ValueAnalysis(b)
        val opaque = b.entries().map { it.second.cond }.filter { isOpaque(b, values, it) }.map { b.say(it) }.distinct()
        val sketch = b.sketch()
        return if (opaque.isEmpty()) Verdict.Possible(sketch) else Verdict.NoClashFound(sketch, opaque)
    }

    /**
     * Whether the tableau cannot reason about the condition exactly. The tableau understands refinement names,
     * comparisons of a field with `true` or `false`, whether an optional record field is present, and the comparisons
     * that [ValueAnalysis.isExactCompare] accepts. A collection rule is also opaque when the tableau could not
     * read the source of the collection. A comparison under a `not` stays opaque, because the tableau adds no
     * edges for a negated comparison.
     */
    private fun isOpaque(b: Branch, values: ValueAnalysis, c: Condition): Boolean = when {
        // A collection held by an absent record is empty, so the collection rule is met and is not opaque.
        c is AtLeast -> b.resolveSource(c.collection, create = false) == null && !b.isAbsentSource(c.collection)
        c is AtMost -> b.resolveSource(c.collection, create = false) == null && !b.isAbsentSource(c.collection)
        !isAtom(c) -> false
        presenceOf(c) != null -> false
        mentionsRecordField(c) -> true
        else -> {
            val atom = if (c is Not) c.inner else c
            when (atom) {
                is InRefinement -> false
                is Present -> !values.isExactPresence(atom.value)
                is Compare -> !(isBooleanTest(atom) || (c !is Not && values.isExactCompare(atom)))
                else -> true
            }
        }
    }

    private fun isBooleanTest(c: Compare) =
        (c.left as? Literal)?.kind == "boolean" || (c.right as? Literal)?.kind == "boolean"

    private companion object {
        const val MAX_BRANCHES = 5000
    }
}
