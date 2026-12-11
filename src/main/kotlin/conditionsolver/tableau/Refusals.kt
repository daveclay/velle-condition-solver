package conditionsolver.tableau

import conditionsolver.conditions.AllOf
import conditionsolver.conditions.Always
import conditionsolver.conditions.And
import conditionsolver.conditions.Arithmetic
import conditionsolver.conditions.AtLeast
import conditionsolver.conditions.AtMost
import conditionsolver.conditions.Collection
import conditionsolver.conditions.Compare
import conditionsolver.conditions.CompareOp
import conditionsolver.conditions.Condition
import conditionsolver.conditions.ConditionPrinter
import conditionsolver.conditions.Conditional
import conditionsolver.conditions.Conditions
import conditionsolver.conditions.Count
import conditionsolver.conditions.Defined
import conditionsolver.conditions.DerivedHolds
import conditionsolver.conditions.DerivedValue
import conditionsolver.conditions.Direction
import conditionsolver.conditions.Element
import conditionsolver.conditions.Expansion
import conditionsolver.conditions.Field
import conditionsolver.conditions.InRefinement
import conditionsolver.conditions.Latest
import conditionsolver.conditions.Literal
import conditionsolver.conditions.Never
import conditionsolver.conditions.Not
import conditionsolver.conditions.Now
import conditionsolver.conditions.Or
import conditionsolver.conditions.Present
import conditionsolver.conditions.RecordRef
import conditionsolver.conditions.RecordValue
import conditionsolver.conditions.Related
import conditionsolver.conditions.Rewriter
import conditionsolver.conditions.Subject
import conditionsolver.conditions.Sum
import conditionsolver.conditions.UnresolvedValue
import conditionsolver.conditions.Value
import conditionsolver.conditions.and
import conditionsolver.conditions.atLeast
import conditionsolver.conditions.atMost
import conditionsolver.conditions.normalize
import conditionsolver.conditions.or
import conditionsolver.conditions.unresolvedReasons
import velle.Assignment
import velle.BodyItem
import velle.Creation
import velle.DeleteStmt
import velle.ForEach
import velle.PathExpr
import velle.Printer
import velle.RefName
import velle.RuleDecl
import velle.StoredProp
import velle.VType

/** What the tableau concludes about one rule and one constraint. */
enum class RefusalKind(val word: String) {
    /**
     * Every firing of the rule ends its transaction in a state that the constraint refuses, on every path through the consequences that the rule sets off,
     * and no firing that could still be waiting to run in the same transaction moves what the constraint reads. The rule can never succeed, so the spec
     * contradicts itself whatever the input.
     */
    ERROR("error"),

    /**
     * Some firing of the rule ends its transaction in a state that the constraint refuses, and some firing does not (or the tableau could not tell whether some firing
     * does not). An input of the first kind is refused when the transaction ends instead of at the door. That is not an error.
     */
    REFUSED_AT_END("inputs refused at transaction end"),

    /**
     * The rule names a schedule, so a tick fires the rule with nobody waiting for the answer, and the rule is held to the strict test: some firing of the
     * rule, together with every consequence that the firing sets off in the same transaction, can end in a state that a constraint forbids. A refused
     * firing comes back at every tick until someone fixes the record or the spec.
     */
    SCHEDULED_ERROR("error: a scheduled firing can end in a forbidden state"),

    /** The trigger of the rule can never hold, so the rule never fires. The finding is a note, not an error. */
    NEVER_FIRES("rule can never fire"),

    /** The tableau could not decide, and the reason says what stopped the tableau. */
    COULD_NOT_TELL("could not tell"),

    /** The tableau showed that the written state never meets the forbidden configuration. */
    SAFE("safe"),
}

/** One answer: the rule [rule], the constraint [constraint], and the write [write] that moves the constraint. */
data class RefusalFinding(
    val rule: String,
    val constraint: String,
    val write: String,
    val kind: RefusalKind,
    val reason: String,
    /** A sketch of a state that breaks the constraint: an example of an input that is refused when the transaction ends. */
    val witness: String? = null,
    /** For [RefusalKind.REFUSED_AT_END]: whether the tableau showed that some firing succeeds (true) or could not tell (false). */
    val someFiringSucceeds: Boolean = true,
    /** The prohibitions that the tableau assumed about the state that the rule reads: "all" or "between". */
    val readState: String = "",
    /** For [RefusalKind.REFUSED_AT_END]: how much attention the case deserves. See [Attention]. */
    val attention: Attention? = null,
    /** For the cases that the report shows by default: the conjunction that describes the refused inputs, printed with the condition printer. */
    val inputCondition: String? = null,
    /** For the cases that the report shows by default: the range of an act field among the refused inputs, one sentence for each field, when the range is cheap to find. */
    val ranges: List<String> = emptyList(),
    /** What the independent evaluator made of [witness]: the state before the write is checked, and so is the state after the write. Null when the question kept no witness. */
    val witnessCheck: CheckOutcome? = null,
    /** For [RefusalKind.REFUSED_AT_END] with a firing that succeeds: a sketch of an input that sets off the rule and leaves a state that the constraint accepts. */
    val complementWitness: String? = null,
    /** What the independent evaluator made of [complementWitness]. */
    val complementCheck: CheckOutcome? = null,
    /** The example that [witness] prints, as a state that the evaluator can read, or null when the tableau built none. */
    val witnessExample: Example? = null,
    /** For a finding that follows a consequence: the path through the consequences that ends in the forbidden state, in words. Empty for a rule with no consequence that touches the constraint. */
    val path: String = "",
    /** The concrete run of the whole transaction on [witnessExample], as [TransactionResult.report] prints the run. Null when no run was tried. */
    val runReport: String? = null,
    /** What the concrete run made of [witnessExample]: the run must settle with the constraint broken. Null when no run was tried. */
    val runCheck: CheckOutcome? = null,
    /** For [RefusalKind.REFUSED_AT_END] with a firing that succeeds: the concrete run of the whole transaction on the example of [complementWitness]. */
    val complementRunReport: String? = null,
    /** What the concrete run made of the example of [complementWitness]: the run must settle without the constraint newly broken. */
    val complementRunCheck: CheckOutcome? = null,
)

/**
 * An advisory: the constraint [constraint] already follows from the rules. [creators] names the rules that create records of the constrained shape,
 * and [steps] has one sentence for each rule that creates or changes such a record.
 */
data class GuaranteedConstraint(val constraint: String, val creators: List<String>, val steps: List<String>)

/**
 * An advisory: the refusal [refusal] over the transient act [act] turns away only acts for which the rule [rule] would write a state that the
 * constraint [constraint] refuses, so the transaction would roll back anyway. [write] says what the rule writes.
 */
data class DuplicatedRefusal(val refusal: String, val act: String, val rule: String, val constraint: String, val write: String)

/** A place where an advisory could not be decided, with the reason. */
data class AdvisoryNote(val subject: String, val why: String)

/** Every finding of one spec, with the prohibitions that the tableau could not read. */
data class SpecRefusals(
    val spec: String,
    val findings: List<RefusalFinding>,
    val unreadable: List<SkippedProhibition>,
    val millis: Long,
    val guaranteed: List<GuaranteedConstraint> = emptyList(),
    val duplicated: List<DuplicatedRefusal> = emptyList(),
    val notes: List<AdvisoryNote> = emptyList(),
    val bounds: ProvenBounds = ProvenBounds.NONE,
) {
    fun count(kind: RefusalKind) = findings.count { it.kind == kind }
    fun count(attention: Attention) = findings.count { it.kind == RefusalKind.REFUSED_AT_END && it.attention == attention }

    /** The inputs that are refused at the end and that the author probably did not see coming: the cases that the default report lists. */
    val unexpected: List<RefusalFinding> get() = findings.filter { it.attention == Attention.DOOR_GAP || it.attention == Attention.MISSING_DOOR_CHECK }
}

/** A form that the first version does not follow. The message becomes the reason of a "could not tell" finding. */
private class Unsupported(why: String) : RuntimeException(why, null, false, false)

/**
 * Finds the rules that can leave a state that a constraint refuses at the end of a transaction.
 *
 * A constraint is a `never` or a `requires` over a kept shape, and the constraint must hold in the settled state at the end of the
 * transaction. A refusal is a prohibition over a transient act, and Velle checks the refusal once, when the act arrives, before any rule runs, so no
 * rule can break a refusal. The required references that hold their target are constraints of the same kind.
 *
 * For each rule and each constraint that the rule moves, the analysis asks the tableau one question about the state that the
 * rule leaves behind. The question has these parts, all written about the record that the rule is about:
 * - the trigger of the rule holds;
 * - the written state meets the forbidden configuration of the constraint.
 *
 * The state that the rule reads holds the prohibitions of [ProhibitionUse.ALL] when the input sets the rule off directly, and holds
 * the prohibitions of [ProhibitionUse.BETWEEN_COMMITS] otherwise. See [readsBooks].
 *
 * How the written state is described, without a new kind of node in the tableau:
 * - An assignment `w.f = e` changes the field `f` of the record `w`. The forbidden configuration of the constraint is read
 *   about the record `w` itself, and every read of `f` on that record becomes `e`, which is read in the state before the write.
 * - A creation `C from { ... }` makes a record that the pre-state does not hold. The forbidden configuration may hold for the
 *   new record, in which case every field read on the record is replaced by the expression of the creation block (or by the
 *   default of the field), or the forbidden configuration may hold for a record that already exists, in which case the only
 *   change is in the counts over `C`. A count over `C` grows by one when the new record belongs to the counted collection, so
 *   `count(c) >= n` becomes `count(c) >= n or (new record belongs and count(c) >= n - 1)`.
 * - A deleted record that a required reference holds is a refused state when a record still points at the deleted record at the end.
 *
 * Anything else, such as a constraint that reads the written record through a link of another record, a sum over changed members,
 * or a write inside a `for each` block, gives "could not tell" with the reason.
 */
class Refusals(private val conditions: Conditions) {
    private val model = conditions.model
    private val writes = RuleWrites(model)
    private val movement = ProhibitionMovement(model, writes)
    private val checker = RefusalChecker(conditions)
    /** The bounds that the rules keep (see [InductiveFacts]), which hold in every state that the acts and the rules can produce, so the questions use them as facts. */
    private val bounds: ProvenBounds by lazy {
        try {
            InductiveFacts(conditions) { rule -> RuleContext(rule).booksRead }.prove()
        } catch (e: RuntimeException) {
            ProvenBounds.NONE
        }
    }
    private val settled by lazy { Tableau(conditions, prohibitionUse = ProhibitionUse.ALL, provenBounds = bounds.proven) }

    /**
     * The tableau for the proof that a constraint already follows from the rules. The proof uses no bound from the rules: the proof of a bound may rest on a prohibition,
     * and a prohibition that rests on a bound would then rest on itself.
     */
    private val settledPlain by lazy { Tableau(conditions, prohibitionUse = ProhibitionUse.ALL) }
    private val arriving by lazy {
        ArrivingRecord(conditions, writes, movement, ::firesOnCommit) { rule -> conditions.rules.map { it.name }.filter { it != rule && rule in cascadeOf(it) }.toSet() }
    }
    private val betweenCommits by lazy { Tableau(conditions, prohibitionUse = ProhibitionUse.BETWEEN_COMMITS, provenBounds = bounds.proven) }

    /** A constraint that the tableau can read: [expanded] is the forbidden configuration, written about a record of [base]. */
    private class Constraint(val number: Int, val label: String, val base: String, val expanded: Condition)

    private val constraints = mutableListOf<Constraint>()
    private val unreadable = mutableListOf<SkippedProhibition>()

    init {
        conditions.prohibitions.forEachIndexed { i, p ->
            if (model.isOverRequestsOnly(p.decl)) return@forEachIndexed
            val expanded = conditions.expanded(p.condition)
            val base = p.bases.singleOrNull()
            val unresolved = expanded.unresolvedReasons()
            when {
                base == null -> unreadable += SkippedProhibition(i + 1, p.written, "the prohibition has no single base shape")
                unresolved.isNotEmpty() -> unreadable += SkippedProhibition(i + 1, p.written, "the condition has an unresolved part: ${unresolved.first()}")
                else -> constraints += Constraint(i + 1, "${i + 1}: ${p.written}", base, expanded)
            }
        }
    }

    fun run(spec: String): SpecRefusals {
        val started = System.nanoTime()
        bounds
        val findings = mutableListOf<RefusalFinding>()
        for (rule in conditions.rules) findings += ruleFindings(rule.name)
        val guaranteed = mutableListOf<GuaranteedConstraint>()
        val duplicated = mutableListOf<DuplicatedRefusal>()
        val notes = mutableListOf<AdvisoryNote>()
        findGuaranteed(guaranteed, notes)
        findDuplicated(duplicated, notes)
        return SpecRefusals(spec, findings, unreadable, (System.nanoTime() - started) / 1_000_000, guaranteed, duplicated, notes, bounds)
    }

    // ── The rules ───────────────────────────────────────────────────────────

    private fun shapesNamed(name: String): Set<String> = setOf(name) + model.basesOf(name)
    private fun sameShape(a: String, bs: Set<String>): Boolean = a in bs || model.basesOf(a).any { it in bs }
    private fun sameShape(a: String, b: String): Boolean = sameShape(a, shapesNamed(b))

    /** One statement of a rule body, with whether the statement sits inside a `for each` block. */
    private class Statement<T>(val item: T, val inLoop: Boolean)

    private class Body(
        val assigns: List<Statement<Assignment>>,
        val creates: List<Statement<Creation>>,
        val deletes: List<Statement<DeleteStmt>>,
    )

    private fun bodyOf(items: List<BodyItem>): Body {
        val a = mutableListOf<Statement<Assignment>>()
        val c = mutableListOf<Statement<Creation>>()
        val d = mutableListOf<Statement<DeleteStmt>>()
        fun walk(list: List<BodyItem>, loop: Boolean) {
            for (item in list) when (item) {
                is Assignment -> a += Statement(item, loop)
                is Creation -> c += Statement(item, loop)
                is DeleteStmt -> d += Statement(item, loop)
                is ForEach -> walk(item.body, true)
                else -> {}
            }
        }
        walk(items, false)
        return Body(a, c, d)
    }

    /** Everything that [ruleFindings] needs to know about the rule, so that the questions share the work. */
    private inner class RuleContext(val name: String) {
        val resolved = conditions.rules.first { it.name == name }
        val decl: RuleDecl = resolved.decl
        val subject: String? = resolved.bases.singleOrNull()
        val refinedAs: String? = (decl.condition as? RefName)?.name?.takeIf { it in model.refinements }
        val body = bodyOf(decl.body)
        val trigger: Condition = conditions.expanded(resolved.condition)
        val booksRead = subject != null && readsBooks(this)
        val use get() = if (booksRead) ProhibitionUse.ALL else ProhibitionUse.BETWEEN_COMMITS

        /**
         * The tableau that answers the questions about the rule. While a proof that a constraint already follows from the rules is running
         * ([proving]), a rule that reads a state between commits must not use that constraint as a fact: the constraint may be unmoved by the rule
         * and still be broken in that state, by a record that an earlier rule of the same transaction created. A rule that reads the settled books may
         * use the constraint, because the settled books are the state before the write, and the proof assumes the constraint there (see [findGuaranteed]).
         */
        val tableau get() = when {
            booksRead -> if (proving != null) settledPlain else settled
            proving != null -> betweenCommitsWithout(proving!!.number)
            else -> betweenCommits
        }
        val readState get() = if (booksRead) "all" else "between"

        /** The parts of the question that say the rule fires: the trigger holds for the record. A rule that fires on leaving or deletion reads no fact about the record. */
        val triggerParts: List<Condition> get() = if (decl.trigger.exit) emptyList() else listOf(trigger)

        fun value(expr: velle.Expr): Value {
            val v = conditions.writtenValue(expr, subject!!, refinedAs)
            v.unresolvedReasons().firstOrNull()?.let { throw Unsupported("the expression ${Printer.expr(expr)} is not resolved: $it") }
            return v
        }
    }

    /**
     * Whether the state that the rule reads is a settled state of the books (every constraint holds), as opposed to a state between commits.
     * A rule on a schedule and a rule behind `after commit` run in a transaction of their own, which starts from the settled books. A rule that
     * fires on commit reads the books when the input sets the rule off directly: the rule is about an act or a part that arrives with the
     * act, and no other rule can bring a record into the rule's condition later (a refinement of a transient act is decided once, at arrival, and a refinement
     * of a kept act counts only when no rule can move what the refinement reads). Every other rule reads a state between commits.
     */
    private fun readsBooks(ctx: RuleContext): Boolean {
        val decl = ctx.decl
        if (decl.preposition == "after" || decl.triggers.any { it != "commit" }) return true
        // A transient act, and a part that arrives with one, is never in the state, so a refinement of it is decided once, when the act arrives.
        if (ctx.resolved.bases.all { it in model.transients }) return true
        val arrivals = model.exposed + model.exposed.flatMap { model.closureShapes(it) }
        if (ctx.resolved.bases.any { it !in arrivals }) return false
        val moves = movement.moves(ctx.trigger) ?: return false
        return moves.none { it.shape != "?" }
    }

    private fun ruleFindings(ruleName: String): List<RefusalFinding> {
        val ctx = RuleContext(ruleName)
        val out = mutableListOf<RefusalFinding>()
        if (ctx.subject == null) {
            if (ctx.decl.body.isNotEmpty()) out += RefusalFinding(ruleName, "(every constraint)", "the body of the rule", RefusalKind.COULD_NOT_TELL,
                "The rule has no single base shape, so the tableau cannot tell what the rule writes.")
            return out
        }
        if (ruleName in writes.unresolvedRules) {
            out += RefusalFinding(ruleName, "(every constraint)", "a write that the tableau cannot resolve", RefusalKind.COULD_NOT_TELL,
                "The rule has a write whose path the tableau cannot resolve, so the tableau cannot tell which constraints the write moves. " +
                    writes.unresolved.filter { it.startsWith("the rule $ruleName ") }.joinToString(" ") { "$it." })
        }
        val scheduled = isScheduled(ctx.decl)
        for (c in constraints) {
            val all = movement.moves(c.expanded, c.base) ?: continue
            val moves = all.filter { it.rule == ruleName && it.shape != "?" }
            val inCascade = all.filter { it.rule in cascadeOf(ruleName) }
            val downstream = inCascade.filter { it.shape == "?" || !harmless(c, it) }.map { it.rule }.toSet()
            // A consequence that only adds records where the forbidden configuration needs none, or only removes records that the configuration needs, can produce no
            // forbidden state, but can change a forbidden state into an accepted one.
            val onlyHelps = inCascade.map { it.rule }.toSet() - downstream
            if (moves.isEmpty() && downstream.isEmpty()) continue
            out += when {
                downstream.isNotEmpty() -> followCascade(ctx, c, moves, downstream)
                scheduled -> strictFromSingleWrite(ctx, answer(ctx, c.label, c, moves), emptySet())
                else -> cutByConsequence(ctx, answer(ctx, c.label, c, moves), onlyHelps, setOf(RefusalKind.ERROR, RefusalKind.REFUSED_AT_END))
            }
        }
        for (d in ctx.body.deletes) out += deleteFindings(ctx, d)
        // A rule whose trigger can never hold is called safe above for the wrong reason, so the report says that the rule never fires.
        if (out.any { it.kind == RefusalKind.SAFE } && !ctx.decl.trigger.exit) {
            val alone = try { ctx.tableau.canAllHold(ctx.subject, ctx.triggerParts) } catch (e: RuntimeException) { null }
            if (alone is Verdict.Contradictory) out += RefusalFinding(ruleName, "(every constraint)", "the trigger of the rule", RefusalKind.NEVER_FIRES,
                "The trigger of the rule can never hold, given the facts about the state that the rule reads, so the rule never fires and every answer for the rule is safe for that reason.", readState = ctx.readState)
        }
        return out
    }

    // ── One question about a constraint ─────────────────────────────────────

    private fun answer(ctx: RuleContext, label: String, c: Constraint, allMoves: List<ProhibitionMovement.Move>): RefusalFinding {
        var write = allMoves.first().written?.let { "the assignment $it" } ?: "a write of the rule"
        // A write that only adds records where the constraint needs fewer of them, or only removes records where the constraint needs more of them, cannot break the constraint.
        val (harmless, moves) = allMoves.partition { harmless(c, it) }
        if (moves.isEmpty()) {
            val m = harmless.first()
            val what = if (m.kind == ProhibitionMovement.Move.Kind.DELETE) "deleting ${m.shape} records" else "creating ${m.shape} records"
            val effect = if (m.kind == ProhibitionMovement.Move.Kind.DELETE) "only removes records that the forbidden configuration needs" else "only adds records that the forbidden configuration needs to be absent"
            return RefusalFinding(ctx.name, label, what, RefusalKind.SAFE,
                "The forbidden configuration reads ${m.shape} records only in a way that $what $effect, so the write cannot produce the forbidden configuration.", readState = ctx.readState)
        }
        return try {
            moves.firstNotNullOfOrNull { it.unsupported }?.let { throw Unsupported(it) }
            val asked = askedForConstraint(ctx, c, moves)
            write = asked.write
            conclude(ctx, label, asked.write, listOf(asked.post), movers = { moversOfConstraint(c) }, classify = true,
                checking = Checking(Goal.Forbidden(c.base, c.expanded), asked.writes))
        } catch (e: Unsupported) {
            RefusalFinding(ctx.name, label, write, RefusalKind.COULD_NOT_TELL, "${e.message}.".replace("..", "."), readState = ctx.readState)
        }
    }

    /**
     * Whether the write cannot produce the forbidden configuration of the constraint, whatever the write puts in the records. A creation of
     * records of a shape is harmless when the forbidden configuration reads that shape only where the configuration needs the records to be
     * absent, and the constraint is not about the created shape itself. A deletion is harmless when the configuration reads the shape only where the
     * configuration needs the records to exist, and the configuration does not read the shape through a link of another record.
     */
    private fun harmless(c: Constraint, m: ProhibitionMovement.Move): Boolean {
        val deleting = when (m.kind) {
            ProhibitionMovement.Move.Kind.DELETE -> true
            ProhibitionMovement.Move.Kind.CREATE -> false
            else -> return false
        }
        val shapes = shapesNamed(m.shape)
        if (!deleting && sameShape(c.base, shapes)) return false
        return Polarity(shapes, wanted = deleting).condition(c.expanded, true)
    }

    /**
     * Checks that every collection of the given shapes sits where [wanted] says: true when the collection must be read in a position that holds more
     * easily when the collection has more members, false for the opposite position. A count, a sum, or a selection over such a collection has no
     * direction, so the check fails.
     */
    private inner class Polarity(val shapes: Set<String>, val wanted: Boolean) {
        private fun touches(c: Collection) = sameShape(c.elementShape, shapes)

        fun condition(c: Condition, positive: Boolean): Boolean = when (c) {
            is And -> c.parts.all { condition(it, positive) }
            is Or -> c.parts.all { condition(it, positive) }
            is Not -> condition(c.inner, !positive)
            is Compare -> value(c.left) && value(c.right)
            is Present -> value(c.value)
            is AtLeast -> (!touches(c.collection) || positive == wanted) && collection(c.collection, positive)
            is AtMost -> (!touches(c.collection) || !positive == wanted) && collection(c.collection, !positive)
            is Defined -> condition(c.definition, positive)
            is DerivedHolds -> condition(c.definition, positive)
            else -> true
        }

        private fun collection(c: Collection, positive: Boolean): Boolean {
            val from = (c.source as? Related)?.from?.let { value(it) } ?: true
            return from && (c.where?.let { condition(it, positive) } ?: true)
        }

        /** A value passes when no collection of the shapes lies inside it, and the value does not read the shapes through a link. */
        fun value(v: Value): Boolean = when (v) {
            is Field -> value(v.of) && (wanted.not() || (v.of is RecordValue) || shapeOf(v.of)?.let { !sameShape(it, shapes) } ?: true)
            is Arithmetic -> value(v.left) && value(v.right)
            is conditionsolver.conditions.Call -> v.args.all { value(it) }
            is Count -> !touchesInside(v.collection)
            is Sum -> !touchesInside(v.collection)
            is Latest -> !touchesInside(v.collection)
            is Conditional -> !conditionTouches(v.condition) && value(v.then) && value(v.otherwise)
            is DerivedValue -> value(v.definition)
            else -> true
        }

        /** Whether a collection of the shapes lies anywhere inside the collection, the condition, or the value. */
        private inner class Mentions : Rewriter() {
            var found = false
            override fun condition(c: Condition): Condition {
                if ((c is AtLeast && touches(c.collection)) || (c is AtMost && touches(c.collection))) found = true
                return super.condition(c)
            }

            override fun value(v: Value): Value {
                if ((v is Count && touches(v.collection)) || (v is Sum && touches(v.collection)) || (v is Latest && touches(v.collection))) found = true
                return super.value(v)
            }
        }

        private fun touchesInside(c: Collection): Boolean = touches(c) || Mentions().also { it.value(Count(c)) }.found
        private fun conditionTouches(c: Condition): Boolean = Mentions().also { it.condition(c) }.found
    }

    /** The written state, as the forbidden configuration of the constraint read after the write, and a sentence for the write. */
    private class Asked(val write: String, val post: Condition, val writes: List<PlannedWrite>)

    /** What the evaluator needs, beyond the question, to check an example: the writes of the rule and what the state after the writes must show. */
    private class Checking(val goal: Goal, val writes: List<PlannedWrite>) {
        /**
         * Parts that are true of every state and only make the tableau build the records that the writes read: the record that each write names, and the
         * fields that each written value reads. Without them, the question can be answered by a state that lacks a record the rule needs
         * (for `payout.seller = successor`, a state with no payout), and the example then cannot show what the rule does.
         */
        val reach: List<Condition> = buildList {
            fun record(v: Value) { if (v is Field) add(if (v.type is VType.Optional) Present(v) else Compare(CompareOp.EQ, v, v)) }
            fun read(v: Value) {
                when (v) {
                    is Field -> add(Compare(CompareOp.EQ, v, v))
                    is Arithmetic -> { read(v.left); read(v.right) }
                    is conditionsolver.conditions.Call -> v.args.forEach { read(it) }
                    else -> {}
                }
            }
            for (w in writes) when (w) {
                is PlannedWrite.Assign -> { record(w.target); read(w.value) }
                is PlannedWrite.Create -> w.values.values.forEach { read(it) }
                is PlannedWrite.Delete -> record(w.target)
            }
            (goal as? Goal.HolderPoints)?.let { record(it.deleted) }
        }
    }

    private fun askedForConstraint(ctx: RuleContext, c: Constraint, moves: List<ProhibitionMovement.Move>): Asked {
        val creations = ctx.body.creates.filter { s -> moves.any { it.kind == ProhibitionMovement.Move.Kind.CREATE && it.shape == s.item.shape } }
        val assigns = ctx.body.assigns.filter { s -> moves.any { it.kind == ProhibitionMovement.Move.Kind.ASSIGN && it.written == Printer.expr(s.item.target) } }
        if (moves.any { it.kind == ProhibitionMovement.Move.Kind.DELETE }) throw Unsupported("The rule deletes records that the constraint reads")
        if ((creations + assigns).any { it.inLoop }) throw Unsupported("The write sits inside a for each block, so the rule writes many records, and the first version follows one record")
        if (assigns.any { it.item.filter != null }) throw Unsupported("The assignment has a filtered left side, so the rule writes many records")
        return when {
            creations.size == 1 && assigns.isEmpty() -> created(ctx, c, creations.single().item)
            creations.isEmpty() && assigns.isNotEmpty() -> assigned(ctx, c, assigns.map { it.item })
            creations.isEmpty() && assigns.isEmpty() -> throw Unsupported("The tableau could not match the write to a statement of the rule body")
            else -> throw Unsupported("The rule has several writes that the constraint reads (${creations.size} creations and ${assigns.size} assignments), and the first version follows one write")
        }
    }

    // ── Assignment ──────────────────────────────────────────────────────────

    private fun splitTarget(a: Assignment): Pair<PathExpr, String> =
        if (a.target.segs.isEmpty()) PathExpr("this") to a.target.root
        else PathExpr(a.target.root, a.target.segs.dropLast(1)) to a.target.segs.last().name

    private fun shapeOf(v: Value): String? = when (v) {
        is RecordValue -> v.record.shape
        is Field -> v.type.instanceShape()
        else -> null
    }

    private fun assigned(ctx: RuleContext, c: Constraint, assigns: List<Assignment>): Asked {
        val prefixes = assigns.map { Printer.expr(splitTarget(it).first) }.distinct()
        if (prefixes.size > 1) throw Unsupported("The rule assigns fields of several records (${prefixes.joinToString(", ")}), and the first version follows one record")
        val record = ctx.value(splitTarget(assigns.first()).first)
        val shape = shapeOf(record) ?: throw Unsupported("The record that the assignment writes is not a plain record")
        if (!sameShape(shape, c.base)) {
            throw Unsupported("The constraint is about ${c.base} records, and the rule writes a field of a $shape record that the constraint reaches through a link")
        }
        val values = linkedMapOf<String, Value>()
        for (a in assigns) values[splitTarget(a).second] = ctx.value(a.value)
        val anchored = Expansion.Substituter(record).condition(c.expanded)
        val post = normalize(ChangedFields(record, values).condition(anchored))
        val text = assigns.joinToString("; ") { "${Printer.expr(it.target)} = ${Printer.expr(it.value)}" }
        val planned = assigns.map { PlannedWrite.Assign(ctx.value(splitTarget(it).first), splitTarget(it).second, ctx.value(it.value)) }
        return Asked("the assignment $text", post, planned)
    }

    /** Replaces each read of a changed field on the record by the value that the rule writes, and drops the names of refinements, whose definitions say the same. */
    private class ChangedFields(val record: Value, val values: Map<String, Value>) : Unnamed() {
        override fun value(v: Value): Value =
            if (v is Field && v.of == record && v.name in values) values.getValue(v.name) else super.value(v)
    }

    /** Keeps the definitions of refinements and derived values and drops their names, so that a name never stands for the state before a write. */
    private open class Unnamed : Rewriter() {
        override fun condition(c: Condition): Condition = when (c) {
            is Defined -> condition(c.definition)
            is DerivedHolds -> condition(c.definition)
            else -> super.condition(c)
        }

        override fun value(v: Value): Value = if (v is DerivedValue) value(v.definition) else super.value(v)
    }

    // ── Creation ────────────────────────────────────────────────────────────

    /** A record that a rule creates: the shapes that the record counts as, and the values of the fields that the creation block gives. */
    private inner class Created(val shape: String, val values: Map<String, Value>) {
        val shapes = shapesNamed(shape)
        val members = model.membersOf(shape)
    }

    private fun created(ctx: RuleContext, c: Constraint, creation: Creation): Asked {
        if (creation.forExpr != null) throw Unsupported("The creation uses the compact form with for, which the first version does not read")
        val values = linkedMapOf<String, Value>()
        for (f in creation.fields) values[f.name] = conditions.writtenValue(f.value, ctx.subject!!, ctx.refinedAs)
        val made = Created(creation.shape, values)
        val branches = mutableListOf<Condition>()
        // The forbidden configuration holds for the new record.
        if (sameShape(c.base, made.shapes)) branches += normalize(NewRecord(ctx, made, subjectIsNew = true, elementIsNew = false).condition(c.expanded))
        // The forbidden configuration holds for a record that already exists, because a count over the created shape grew.
        val existing = Element(0, c.base)
        val anchored = Expansion.Substituter(RecordValue(existing)).condition(c.expanded)
        // When the constraint reads the created shape in one place only, and that place is a test on a count, the write helps the forbidden configuration
        // only through that place, and the part of the test that does not use the new record is the configuration before the write.
        val sites = Sites(made).also { it.condition(anchored) }
        val deltaOnly = sites.sites == 1 && sites.topLevel
        val after = NewRecord(ctx, made, subjectIsNew = false, elementIsNew = false, deltaOnly = deltaOnly).condition(anchored)
        // Between commits the constraint may already be broken before the write, and the question is about the write.
        val where = if (ctx.booksRead) after else and(listOf(after, normalize(Not(anchored))))
        if (sites.sites > 0) branches += atLeast(1, Collection(AllOf(c.base), c.base, normalize(where)))
        val text = "the creation of a ${creation.shape} record from { ${creation.fields.joinToString(", ") { "${it.name}: ${Printer.expr(it.value)}" }} }"
        return Asked(text, normalize(or(branches)), listOf(PlannedWrite.Create(creation.shape, values)))
    }

    /**
     * Rewrites a condition so that it reads the state after the creation of one record. The record shows up in the condition as the subject
     * ([subjectIsNew]), or as the element of a collection one step out ([elementIsNew], which is the element at the current depth).
     */
    private inner class NewRecord(
        val ctx: RuleContext,
        val made: Created,
        val subjectIsNew: Boolean,
        val elementIsNew: Boolean,
        val deltaOnly: Boolean = false,
    ) : Unnamed() {
        private fun isNew(r: RecordRef): Boolean = when (r) {
            is Subject -> subjectIsNew && sameShape(r.shape, made.shapes)
            is Element -> elementIsNew && r.up == depth && sameShape(r.shape, made.shapes)
            else -> false
        }

        private fun newRecord(v: Value) = v is RecordValue && isNew(v.record)

        private fun touches(c: Collection) = sameShape(c.elementShape, made.shapes)

        private val zero = Literal("integer", "0")
        private val one = Literal("integer", "1")

        /** The value that the new record holds in the field. */
        private fun fieldOf(f: Field): Value {
            made.values[f.name]?.let { given ->
                given.unresolvedReasons().firstOrNull()?.let { throw Unsupported("The creation gives ${f.name} as an expression that is not resolved: $it") }
                return given
            }
            val info = made.members[f.name] ?: throw Unsupported("The created ${made.shape} record has no member ${f.name}")
            if (info.timestamp) return Now
            if (info.actor) throw Unsupported("The constraint reads the actor of the created record")
            val declared = model.shapes[made.shape]?.members?.filterIsInstance<StoredProp>()?.firstOrNull { it.name == f.name }
            declared?.initially?.let { expr ->
                val v = conditions.writtenValue(expr, made.shape)
                if (v.unresolvedReasons().isEmpty() && !readsARecord(v)) return v
                throw Unsupported("The default of ${f.name} reads other fields of the created record")
            }
            if (info.type is VType.Optional) return Literal("none", "none")
            throw Unsupported("The creation gives no value for ${f.name}, and the field has no default")
        }

        private fun readsARecord(v: Value): Boolean = when (v) {
            is Field, is RecordValue, is Count, is Sum, is Latest -> true
            is Arithmetic -> readsARecord(v.left) || readsARecord(v.right)
            is conditionsolver.conditions.Call -> v.args.any { readsARecord(it) }
            else -> false
        }

        /** Whether a collection that starts from the new record holds nothing in the state before the new record exists and nothing else is created that joins it. */
        private fun emptyBecauseNew(c: Collection): Boolean {
            val source = c.source as? Related ?: return false
            if (!newRecord(source.from)) return false
            val rel = source.relationship
            if (rel.direction == Direction.BACKWARD) {
                if (writes.creates.any { it.rule == ctx.name && sameShape(rel.declaredOn, it.shapes) }) {
                    throw Unsupported("The rule also creates ${rel.declaredOn} records that may point at the new record")
                }
            } else if (rel.field in made.values) {
                throw Unsupported("The creation fills the collection ${rel.field}")
            }
            return true
        }

        /** The condition under which the new record belongs to the collection, read where the collection is read. */
        private fun newMatches(c: Collection): Condition {
            val source = c.source
            val membership: Condition = when (source) {
                is AllOf -> Always
                is Related -> {
                    val rel = source.relationship
                    if (rel.direction != Direction.BACKWARD) throw Unsupported("The constraint reads a collection of ${rel.target} records that a many field holds, and the new record could join the collection")
                    Compare(CompareOp.EQ, fieldOf(fieldNamed(rel.declaredOn, rel.field)), value(source.from))
                }
                else -> throw Unsupported("The constraint reads a collection that is not resolved")
            }
            val filter = c.where?.let { w -> unshift(NewRecord(ctx, made, subjectIsNew, elementIsNew = true).condition(w)) } ?: Always
            return normalize(and(listOf(membership, filter)))
        }

        private fun fieldNamed(shape: String, name: String): Field {
            val info = model.membersOf(shape)[name] ?: throw Unsupported("The shape $shape has no member $name")
            return Field(RecordValue(Subject(shape)), info.owner, name, info.type, false)
        }

        private fun unshift(c: Condition): Condition = Unshift().condition(c)

        override fun value(v: Value): Value = when {
            v is Field && newRecord(v.of) -> fieldOf(v)
            v is RecordValue && isNew(v.record) -> throw Unsupported("The constraint reads the created record as a whole")
            v is Count && emptyBecauseNew(v.collection) -> zero
            v is Count && touches(v.collection) ->
                Arithmetic("+", Count(collection(v.collection)), Conditional(newMatches(v.collection), one, zero))
            (v is Sum && (touches(v.collection) || emptyBecauseNew(v.collection))) -> throw Unsupported("The constraint sums a collection of ${v.collection.elementShape} records that the rule adds to")
            (v is Latest && (touches(v.collection) || emptyBecauseNew(v.collection))) -> throw Unsupported("The constraint selects from a collection of ${v.collection.elementShape} records that the rule adds to")
            else -> super.value(v)
        }

        override fun condition(c: Condition): Condition = when (c) {
            is AtLeast -> when {
                emptyBecauseNew(c.collection) -> if (c.n <= 0) Always else Never
                touches(c.collection) -> {
                    val matches = newMatches(c.collection)
                    val grown = collection(c.collection)
                    if (deltaOnly) and(listOf(matches, atLeast(c.n - 1, grown)))
                    else or(listOf(AtLeast(c.n, grown), and(listOf(matches, atLeast(c.n - 1, grown)))))
                }
                else -> super.condition(c)
            }
            is AtMost -> when {
                emptyBecauseNew(c.collection) -> Always
                touches(c.collection) -> {
                    val matches = newMatches(c.collection)
                    val grown = collection(c.collection)
                    if (deltaOnly) Never
                    else and(listOf(AtMost(c.n, grown), or(listOf(normalize(Not(matches)), atMost(c.n - 1, grown)))))
                }
                else -> super.condition(c)
            }
            is Compare -> compare(c)
            is Present -> when {
                newRecord(c.value) -> Always
                else -> when (val v = value(c.value)) {
                    is Literal -> if (v.kind == "none") Never else Always
                    else -> Present(v)
                }
            }
            is InRefinement ->
                if (newRecord(c.record)) {
                    if (c.name in made.shapes || c.name in made.shapes.flatMap { model.basesOf(it) }) Always
                    else throw Unsupported("The constraint tests the created record against ${c.name}, which the tableau did not expand")
                } else super.condition(c)
            else -> super.condition(c)
        }

        /** A new record is equal to itself and to no record that exists already. */
        private fun compare(c: Compare): Condition {
            val leftNew = newRecord(c.left)
            val rightNew = newRecord(c.right)
            if (!leftNew && !rightNew) return Compare(c.op, value(c.left), value(c.right))
            val same = leftNew && rightNew
            return when (c.op) {
                CompareOp.EQ -> if (same) Always else Never
                CompareOp.NE -> if (same) Never else Always
                else -> throw Unsupported("The constraint orders the created record")
            }
        }
    }

    /** Counts the places where a condition reads a collection of the created shape, and whether the one place is a test on a count at the top of the condition. */
    private inner class Sites(val made: Created) : Rewriter() {
        var sites = 0
        var topLevel = false

        private fun touches(c: Collection) = sameShape(c.elementShape, made.shapes)

        override fun condition(c: Condition): Condition {
            if ((c is AtLeast && touches(c.collection)) || (c is AtMost && touches(c.collection))) {
                sites++
                if (depth == 0) topLevel = true
            }
            return super.condition(c)
        }

        override fun value(v: Value): Value {
            if ((v is Count && touches(v.collection)) || (v is Sum && touches(v.collection)) || (v is Latest && touches(v.collection))) {
                sites += 2
            }
            return super.value(v)
        }
    }

    /** Moves every reference to a collection further out one step closer, for a condition that leaves the collection that it was read in. */
    private class Unshift : Unnamed() {
        override fun element(e: Element) = if (e.up > depth) Element(e.up - 1, e.shape) else e
    }

    // ── Deleting a record that a required reference holds ───────────────────

    private fun deleteFindings(ctx: RuleContext, d: Statement<DeleteStmt>): List<RefusalFinding> {
        val text = "the deletion of ${Printer.expr(d.item.target)}"
        val out = mutableListOf<RefusalFinding>()
        try {
            val deleted = ctx.value(d.item.target)
            val shape = shapeOf(deleted) ?: throw Unsupported("The deleted record is not a plain record")
            for (holder in model.holdingFields(shape)) {
                val label = "required reference ${holder.shape}.${holder.field}, which holds a $shape record"
                try {
                    if (d.inLoop) throw Unsupported("The deletion sits inside a for each block")
                    val post = holderLeft(ctx, deleted, holder)
                    val found = conclude(ctx, label, text, listOf(post), movers = { moversOfReference(holder) },
                        checking = Checking(Goal.HolderPoints(holder.shape, holder.field, deleted), writesOfBody(ctx)))
                    out += if (isScheduled(ctx.decl)) strictFromSingleWrite(ctx, found, moversOfReference(holder))
                    else cutByConsequence(ctx, found, moversOfReference(holder), RefusalKind.entries.toSet() - RefusalKind.NEVER_FIRES)
                } catch (e: Unsupported) {
                    out += RefusalFinding(ctx.name, label, text, RefusalKind.COULD_NOT_TELL, "${e.message}.".replace("..", "."), readState = ctx.readState)
                }
            }
        } catch (e: Unsupported) {
            out += RefusalFinding(ctx.name, "(required references)", text, RefusalKind.COULD_NOT_TELL, "${e.message}.".replace("..", "."), readState = ctx.readState)
        }
        return out
    }

    /**
     * The condition that a record still points at the deleted record when the rule has finished: a record that the rule neither deletes nor
     * writes still holds the deleted record, the record that the rule re-points still holds the deleted record (when the new value is the
     * deleted record), or a record that the rule creates holds the deleted record.
     */
    private fun holderLeft(ctx: RuleContext, deleted: Value, holder: velle.HoldingField): Condition {
        val info = model.membersOf(holder.shape)[holder.field] ?: throw Unsupported("The shape ${holder.shape} has no member ${holder.field}")
        val parts = mutableListOf<Condition>()
        val element = RecordValue(Element(0, holder.shape))
        val pointsAt = Compare(CompareOp.EQ, Field(element, info.owner, holder.field, info.type, false), deleted)

        val writers = ctx.body.assigns.filter { s ->
            splitTarget(s.item).second == holder.field && model.membersOf(holder.shape).containsKey(holder.field) &&
                run {
                    val prefix = runCatching { shapeOf(ctx.value(splitTarget(s.item).first)) }.getOrNull()
                    prefix == null || sameShape(prefix, holder.shape)
                }
        }
        if (writers.size > 1) throw Unsupported("The rule assigns ${holder.field} of several records")
        if (writers.any { it.inLoop || it.item.filter != null }) throw Unsupported("The rule assigns ${holder.field} of many records")
        val others = mutableListOf<Condition>(pointsAt)
        for (other in ctx.body.deletes) {
            val gone = ctx.value(other.item.target)
            val goneShape = shapeOf(gone)
            if (goneShape != null && sameShape(goneShape, holder.shape)) {
                if (other.inLoop) throw Unsupported("The rule deletes ${holder.shape} records inside a for each block")
                others += Compare(CompareOp.NE, element, gone)
            }
        }
        val writer = writers.singleOrNull()
        if (writer != null) {
            val target = ctx.value(splitTarget(writer.item).first)
            others += Compare(CompareOp.NE, element, target)
            parts += Compare(CompareOp.EQ, ctx.value(writer.item.value), deleted)
        }
        parts += atLeast(1, Collection(AllOf(holder.shape), holder.shape, normalize(and(others))))
        for (s in ctx.body.creates) {
            if (!sameShape(s.item.shape, holder.shape)) continue
            if (s.inLoop || s.item.forExpr != null) throw Unsupported("The rule creates ${holder.shape} records in a way that the first version does not follow")
            val init = s.item.fields.firstOrNull { it.name == holder.field } ?: throw Unsupported("The creation of ${s.item.shape} gives no value for ${holder.field}")
            parts += Compare(CompareOp.EQ, ctx.value(init.value), deleted)
        }
        return normalize(or(parts))
    }

    /**
     * Every write of the rule body that does not sit in a `for each` block or use a form that the check cannot resolve, so that the state after a deletion
     * shows what the whole rule does to the records that point at the deleted record. A statement inside a `for each` block is left out: the question
     * already gives "could not tell" when such a statement writes a record that holds the deleted record.
     */
    private fun writesOfBody(ctx: RuleContext): List<PlannedWrite> {
        val out = mutableListOf<PlannedWrite>()
        fun attempt(plan: () -> PlannedWrite) { try { out += plan() } catch (e: Unsupported) { } }
        for (s in ctx.body.creates) if (!s.inLoop && s.item.forExpr == null) attempt {
            PlannedWrite.Create(s.item.shape, s.item.fields.associate { it.name to conditions.writtenValue(it.value, ctx.subject!!, ctx.refinedAs) })
        }
        for (s in ctx.body.assigns) if (!s.inLoop && s.item.filter == null) attempt {
            PlannedWrite.Assign(ctx.value(splitTarget(s.item).first), splitTarget(s.item).second, ctx.value(s.item.value))
        }
        for (s in ctx.body.deletes) if (!s.inLoop) attempt { PlannedWrite.Delete(ctx.value(s.item.target)) }
        return out
    }

    // ── Asking, and following the rules that the rule sets off ──────────────

    private fun conclude(
        ctx: RuleContext,
        label: String,
        write: String,
        post: List<Condition>,
        movers: () -> Set<String>,
        classify: Boolean = false,
        checking: Checking? = null,
    ): RefusalFinding {
        val reach = checking?.reach.orEmpty()
        val arrival = arriving.facts(ctx.name, ctx.triggerParts + post + reach)
        val verdict = try {
            askArriving(ctx, ctx.triggerParts + post + reach, arrival, trusted = false)
        } catch (e: RuntimeException) {
            return RefusalFinding(ctx.name, label, write, RefusalKind.COULD_NOT_TELL, "The tableau stopped with an error: ${e.message}.", readState = ctx.readState)
        }
        val exit = if (ctx.decl.trigger.exit) " The rule fires when a record leaves a state or is deleted, so the question assumes nothing about the record that the rule reads." else ""
        return when (verdict) {
            is Verdict.Contradictory -> RefusalFinding(ctx.name, label, write, RefusalKind.SAFE,
                "The written state never meets the forbidden configuration.$exit", readState = ctx.readState)
            is Verdict.CouldNotTell -> RefusalFinding(ctx.name, label, write, RefusalKind.COULD_NOT_TELL, "The tableau stopped: ${verdict.why}.", readState = ctx.readState)
            is Verdict.NoClashFound -> RefusalFinding(ctx.name, label, write, RefusalKind.COULD_NOT_TELL,
                "The tableau found no clash but could not show a state, because it does not reason exactly about ${verdict.opaque.take(3).joinToString("; ")}.", readState = ctx.readState)
            is Verdict.Possible -> {
                // Some firing leaves a refused state. The complementary question asks whether some firing avoids the refused state.
                if (proving != null) {
                    return RefusalFinding(ctx.name, label, write, RefusalKind.REFUSED_AT_END, "The rule can leave a state that the constraint refuses.", witness = verdict.sketch.toString(), readState = ctx.readState)
                }
                val complement = try {
                    askArriving(ctx, ctx.triggerParts + normalize(Not(and(post))) + reach, arrival, trusted = true)
                } catch (e: RuntimeException) {
                    Verdict.CouldNotTell("the tableau stopped with an error: ${e.message}")
                }
                var input: Condition? = null
                val finding = when (complement) {
                    is Verdict.Contradictory -> RefusalFinding(ctx.name, label, write, RefusalKind.ERROR,
                        "Every firing of the rule leaves a state that the constraint refuses, and no rule that the rule sets off changes what the constraint reads, so the rule can never succeed.$exit",
                        witness = verdict.sketch.toString(), readState = ctx.readState)
                    is Verdict.Possible -> {
                        val found = RefusalFinding(ctx.name, label, write, RefusalKind.REFUSED_AT_END,
                            "An input that sets off the rule and leaves a state that the constraint refuses is refused when the transaction ends, by the constraint. Some other firing of the rule succeeds.$exit",
                            witness = verdict.sketch.toString(), readState = ctx.readState, attention = Attention.DEPENDS_ON_BOOKS,
                            complementWitness = complement.sketch.toString())
                        if (!classify) found else {
                            val attended = try { attend(ctx, post.single()) } catch (e: RuntimeException) { Attended(Attention.DEPENDS_ON_BOOKS) }
                            input = attended.conjunction
                            found.copy(attention = attended.attention, inputCondition = attended.condition, ranges = attended.ranges)
                        }
                    }
                    is Verdict.CouldNotTell -> RefusalFinding(ctx.name, label, write, RefusalKind.REFUSED_AT_END,
                        "An input that sets off the rule and leaves a state that the constraint refuses is refused when the transaction ends, by the constraint. The tableau could not tell whether some firing succeeds: ${complement.why}.$exit",
                        witness = verdict.sketch.toString(), someFiringSucceeds = false, readState = ctx.readState, attention = Attention.DEPENDS_ON_BOOKS)
                    is Verdict.NoClashFound -> RefusalFinding(ctx.name, label, write, RefusalKind.REFUSED_AT_END,
                        "An input that sets off the rule and leaves a state that the constraint refuses is refused when the transaction ends, by the constraint. The tableau could not tell whether some firing succeeds, because the tableau does not reason exactly about ${complement.opaque.take(3).joinToString("; ")}.$exit",
                        witness = verdict.sketch.toString(), someFiringSucceeds = false, readState = ctx.readState, attention = Attention.DEPENDS_ON_BOOKS)
                }
                val example = verdict.sketch.example ?: verdict.sketch.unchecked?.example
                if (checking == null) finding.copy(witnessExample = example) else {
                    val (runReport, runCheck) = runWhole(ctx, example, label, checking.goal, expectBroken = true)
                    val (complementReport, complementRun) = (complement as? Verdict.Possible)?.let { c ->
                        runWhole(ctx, c.sketch.example ?: c.sketch.unchecked?.example, label, checking.goal, expectBroken = false)
                    } ?: (null to null)
                    withWaiting(ctx, finding.copy(
                        witnessExample = example,
                        witnessCheck = checkExample(ctx, verdict.sketch, checking, succeeds = false, input = input, arrival = arrival),
                        complementCheck = (complement as? Verdict.Possible)?.let { checkExample(ctx, it.sketch, checking, succeeds = true, input = null, arrival = arrival) },
                        runReport = runReport, runCheck = runCheck, complementRunReport = complementReport, complementRunCheck = complementRun,
                    ), movers())
                }
            }
        }
    }

    /**
     * Asks the tableau whether one record of the subject of the rule can meet [parts], together with the fact that an arriving record is new ([arrival], see
     * [ArrivingRecord]). The fact is a true statement about the state that the rule reads, so a question that asks "can the end state be allowed" may rely on the fact
     * ([trusted]). A question that asks "can the end state be forbidden" may not rely on the fact when the fact makes the question impossible: a record that an earlier
     * sibling created is not modelled by the fact, and could make the forbidden state possible. Such a question falls back to the question without the fact.
     */
    private fun askArriving(ctx: RuleContext, parts: List<Condition>, arrival: ArrivalFacts, trusted: Boolean): Verdict {
        if (arrival.isEmpty) return ctx.tableau.canAllHold(ctx.subject!!, parts)
        val verdict = ctx.tableau.canAllHold(ctx.subject!!, parts + arrival.conditions)
        return if (!trusted && verdict is Verdict.Contradictory) ctx.tableau.canAllHold(ctx.subject!!, parts) else verdict
    }

    /** Runs the independent check of [sketch], the example of a question that the tableau called possible. */
    private fun checkExample(ctx: RuleContext, sketch: Sketch, checking: Checking, succeeds: Boolean, input: Condition?, arrival: ArrivalFacts): CheckOutcome {
        val example = sketch.example ?: sketch.unchecked?.example
            ?: return CheckOutcome.unchecked(sketch.unchecked?.why ?: "the tableau built no example for this answer")
        val plan = CheckPlan(ctx.tableau.prohibitionSet, ctx.triggerParts, checking.writes, checking.goal, input, arrival.links)
        val outcome = try {
            checker.check(example, plan, succeeds)
        } catch (e: RuntimeException) {
            return CheckOutcome.unchecked("the check stopped with an error: ${e.message}")
        }
        // The tableau's own check of the question rejected the example, which the steps above may not see, because the steps read the real state after the write.
        val own = sketch.unchecked?.takeIf { it.rejected && sketch.example == null }
        return if (own == null) outcome else CheckOutcome(outcome.disagreements + StepFailure(0, "the tableau's own check of the question rejected the example: ${own.why}"), outcome.unchecked)
    }

    /**
     * Sorts an input that is refused when the transaction ends, for the default report. The rule must be set off directly by an act (a transient act, or a kept
     * act that arrives from outside), and the state that the rule reads must be the settled books, so that the refusals of the act are facts about the input.
     *
     * - The refusals of the act are the prohibitions over the act: the refusals over a transient act, and the prohibitions over a kept act.
     * - A refusal is relevant when the refusal reads at least one field of the act that the refused configuration reads after the write.
     * - With a relevant refusal, the case is [Attention.DOOR_GAP]: the tableau already found an input that passes every refusal and is still refused at the end.
     *   (Listed here before the next point, which is checked first.)
     * - A refused configuration that reads anything but scalar fields of the act and literals (a key, a count, a held reference, a field of another record, the clock)
     *   is [Attention.DEPENDS_ON_BOOKS] before any refusal is considered, because the door cannot decide such a refusal from the input alone.
     * - Otherwise, with no relevant refusal, the case is [Attention.MISSING_DOOR_CHECK].
     *
     * The conjunction that describes the refused inputs is the trigger, the negation of each relevant refusal, and the refused configuration after the write.
     */
    private fun attend(ctx: RuleContext, post: Condition): Attended {
        val neutral = Attended(Attention.DEPENDS_ON_BOOKS)
        val act = ctx.subject ?: return neutral
        if (!ctx.booksRead || ctx.decl.trigger.exit || (act !in model.transients && act !in model.exposed)) return neutral
        val written = directReads(post)
        // A refused configuration that reads the books cannot move to the door, whatever the refusals of the act say.
        if (written.isEmpty() || !dependsOnScalarFieldsOnly(post)) return neutral
        val doors = conditions.prohibitions
            .filter { p -> p.bases == setOf(act) && (model.isOverRequestsOnly(p.decl) || act in model.exposed) }
            .map { conditions.expanded(it.condition) }
            .filter { it.unresolvedReasons().isEmpty() }
        val relevant = doors.filter { d -> directReads(d).any { it in written } }
        val attention = when {
            relevant.isNotEmpty() -> Attention.DOOR_GAP
            else -> Attention.MISSING_DOOR_CHECK
        }
        val conjunction = normalize(and(ctx.triggerParts + relevant.map { normalize(Not(it)) } + post))
        val fields = directFields(conjunction).filterValues { it.type.instanceShape() == null }
        val ranges = fields.mapNotNull { (name, field) ->
            rangeOf(name, field, conjunction) { cell ->
                when (ctx.tableau.canAllHold(act, ctx.triggerParts + post + cell)) {
                    is Verdict.Contradictory -> false
                    is Verdict.Possible -> true
                    else -> null
                }
            }
        }
        return Attended(attention, ConditionPrinter.print(conjunction, 0), ranges, conjunction)
    }

    // ── Rules on a schedule: the strict test ────────────────────────────────

    /** Whether the rule names a schedule in its header, with or without `after commit`. */
    private fun isScheduled(decl: RuleDecl) = decl.triggers.any { it != "commit" }

    /**
     * Turns the answer about one write of a scheduled rule into the strict answer, when no rule that the rule sets off moves what the constraint reads
     * ([movers] holds the rules that move the constraint, and the answer is only about the rule's own write). Then the end state of the tick's transaction is
     * the state that the rule's own write leaves, so a state that some firing can leave and that the constraint forbids is an error, whether or not another
     * firing succeeds. The concrete run of the whole transaction then checks the example. A rule among [movers] that the rule sets off leaves the answer
     * undecided, because this function does not follow the consequence.
     */
    private fun strictFromSingleWrite(ctx: RuleContext, f: RefusalFinding, movers: Set<String>): RefusalFinding {
        cutByConsequence(ctx, f, movers, RefusalKind.entries.toSet() - RefusalKind.NEVER_FIRES).let { if (it !== f) return it }
        if (f.kind != RefusalKind.ERROR && f.kind != RefusalKind.REFUSED_AT_END) return f
        val exit = if (ctx.decl.trigger.exit) " The rule fires when a record leaves a state or is deleted, so the question assumes nothing about the record that the rule reads." else ""
        val error = f.copy(
            kind = RefusalKind.SCHEDULED_ERROR,
            reason = "The rule names a schedule, so a tick fires the rule with nobody waiting for the answer. A firing for a record that meets the condition of the rule on settled books can leave a state that the constraint refuses, " +
                "and no rule that the rule sets off changes what the constraint reads, so the transaction of the tick can end in that state. A refused firing comes back at every tick until someone fixes the record or the spec.$exit",
            attention = null, inputCondition = null, ranges = emptyList(), complementWitness = null, complementCheck = null, someFiringSucceeds = true,
        )
        return confirmByRun(ctx, error)
    }

    /**
     * Ends a finding of the first kinds in [kinds] with "could not tell" when a rule among [movers] that the rule sets off also moves what the constraint reads, because
     * the answer about the rule's own write does not follow the consequence. Returns [f] itself when no such rule exists or the finding has another kind.
     */
    private fun cutByConsequence(ctx: RuleContext, f: RefusalFinding, movers: Set<String>, kinds: Set<RefusalKind>): RefusalFinding {
        val followed = movers.intersect(cascadeOf(ctx.name)).sorted()
        if (followed.isEmpty() || f.kind !in kinds) return f
        return f.copy(kind = RefusalKind.COULD_NOT_TELL, reason = "A rule that the rule sets off (${followed.joinToString(", ")}) also moves what the constraint reads, and the first version does not follow the consequence of this write, so the path is cut here.",
            witness = null, witnessExample = null, witnessCheck = null, complementCheck = null, runCheck = null, runReport = null, complementRunCheck = null, complementRunReport = null,
            attention = null, inputCondition = null, ranges = emptyList(), complementWitness = null)
    }

    /** Runs the whole transaction on the example of [f], with the independent run, and records what the run made of the example. */
    private fun confirmByRun(ctx: RuleContext, f: RefusalFinding): RefusalFinding {
        val (report, check) = runWhole(ctx, f.witnessExample, f.constraint, null, expectBroken = true)
        return f.copy(runReport = report, runCheck = check)
    }

    private val runEvaluator = Evaluator(conditions)

    /**
     * Fires the rule for the record #0 of [example], which is the state that the rule reads, and runs every consequence that fires on commit, without the tableau.
     * With [expectBroken], the settled state must break the constraint [label]. Without it, the settled state must hold no record that breaks the constraint and
     * that did not break the constraint in [example] already, because a state that a rule reads between commits may hold a record that the rule did not break.
     * [goal] says how to find the records that already broke the constraint, and is needed only without [expectBroken]. Returns the printed run and what the run made of the example.
     */
    private fun runWhole(ctx: RuleContext, example: Example?, label: String, goal: Goal?, expectBroken: Boolean): Pair<String?, CheckOutcome> {
        if (example == null) return null to CheckOutcome.unchecked("the tableau built no example to run")
        val result = try {
            TransactionRun(conditions).run(example, TransactionStart.Direct(ctx.name, 0))
        } catch (e: RuntimeException) {
            return null to CheckOutcome.unchecked("the run stopped with an error: ${e.message}")
        }
        val check = when (result) {
            is TransactionResult.CutShort -> CheckOutcome.unchecked("the run was cut short: ${result.why}")
            is TransactionResult.CannotRun -> CheckOutcome.unchecked("the run cannot go on: ${result.why}")
            is TransactionResult.Settled -> {
                val mine = result.broken.filter { it.label.startsWith(label) || label.startsWith(it.label.substringBefore(" (#")) }
                if (expectBroken) {
                    if (mine.isNotEmpty()) CheckOutcome(emptyList(), emptyList())
                    else CheckOutcome(listOf(StepFailure(0, "the run settles without breaking $label" +
                        if (result.broken.isEmpty()) "" else ", and breaks ${result.broken.joinToString("; ") { it.label }} instead")), emptyList())
                } else {
                    var undecided: String? = null
                    val already = mutableSetOf<Int>()
                    (goal as? Goal.Forbidden)?.let { g ->
                        for (r in example.records.filter { sameShape(it.shape, g.base) }) {
                            when (runEvaluator.holds(example, r.id, g.condition)) {
                                true -> already += r.id
                                false -> {}
                                null -> undecided = undecided ?: "the constraint $label for record #${r.id} in the example: ${runEvaluator.why ?: "the evaluator could not decide"}"
                            }
                        }
                    }
                    val newly = mine.flatMap { it.records }.filter { it !in already }
                    when {
                        newly.isNotEmpty() -> CheckOutcome(listOf(StepFailure(0, "the run settles with $label newly broken by ${newly.joinToString(", ") { "#$it" }}, although the example claims that the state is accepted")), emptyList())
                        undecided != null -> CheckOutcome.unchecked(undecided!!)
                        else -> CheckOutcome(emptyList(), emptyList())
                    }
                }
            }
        }
        return result.report() to check
    }

    /**
     * The tree of consequences for a scheduled rule, when a rule that the rule sets off ([downstream]) moves the constraint too. The first version follows
     * one level of the tree. The consequence must be one rule that the commit of the rule sets off directly, that fires on commit and for the record that
     * the rule writes, and that writes only that record. Every other shape of cascade ends the path with "could not tell", and the finding names the rule
     * and says where the path was cut. The cascade is followed to the end only for this shape, so the finding never claims more than the tree shows.
     */
    private fun followCascade(ctx: RuleContext, c: Constraint, ownMoves: List<ProhibitionMovement.Move>, downstream: Set<String>): RefusalFinding =
        try {
            cascadeQuestion(ctx, c, ownMoves, downstream)
        } catch (e: Unsupported) {
            RefusalFinding(ctx.name, c.label, "the writes of the rule and of its consequences", RefusalKind.COULD_NOT_TELL,
                "The rule sets off ${downstream.sorted().joinToString(", ")}, which moves what the constraint reads, so the end state depends on the consequences. " +
                    "The path is cut here, because the first version follows only one consequence that fires for the record that the rule writes: ${e.message}.".replace("..", "."),
                readState = ctx.readState)
        }

    /**
     * Whether the commit of the rule [q] can set the rule off again, for the record that fired the rule or for another record. The answer is false only when the rule
     * writes nothing but fields of the record that it fires for, and its trigger reads only fields of that record. The record is in the trigger before the commit, because
     * the rule fires for it, so the commit cannot bring the same record into the trigger a second time, and the commit changes no other record that the trigger reads.
     */
    private fun mayRefire(q: RuleContext, subject: String): Boolean {
        if (!setsOffInCascade(q.name, q.name)) return false
        if (q.name in writes.unresolvedRules || writes.creates.any { it.rule == q.name } || writes.deletes.any { it.rule == q.name } || q.body.deletes.isNotEmpty()) return true
        val own = RecordValue(Subject(subject))
        if (q.body.assigns.any { it.inLoop || it.item.filter != null || runCatching { q.value(splitTarget(it.item).first) }.getOrNull() != own }) return true
        val moves = movement.moves(q.trigger)?.filter { it.rule == q.name } ?: return true
        if (moves.any { it.unsupported != null || it.kind != ProhibitionMovement.Move.Kind.ASSIGN }) return true
        return triggerReadsBeyondThis(q)
    }

    /**
     * Whether the expanded trigger of [q] reads a field that [q] writes in any way other than directly on the record that the rule fires for, or reads any collection,
     * count, sum or latest. A read such as `parent.flag` on a self-referential shape, or a collection of records of the same shape, lets a write to one record
     * bring another record into the trigger.
     */
    private fun triggerReadsBeyondThis(q: RuleContext): Boolean {
        val written = q.body.assigns.map { splitTarget(it.item).second }.toSet()
        var beyond = false
        object : Rewriter() {
            override fun value(v: Value): Value {
                when {
                    v is Count || v is Sum || v is Latest -> beyond = true
                    v is Field && v.name in written && !(v.of is RecordValue && (v.of as RecordValue).record is Subject) -> beyond = true
                }
                return super.value(v)
            }

            override fun condition(c: Condition): Condition {
                if (c is AtLeast || c is AtMost) beyond = true
                return super.condition(c)
            }
        }.condition(q.trigger)
        return beyond
    }

    /** Whether a value reads a collection (a count, a sum, a latest, or a test on a collection) anywhere inside. */
    private fun readsCollection(v: Value): Boolean {
        val found = booleanArrayOf(false)
        object : Rewriter() {
            override fun value(v: Value): Value {
                if (v is Count || v is Sum || v is Latest) found[0] = true
                return super.value(v)
            }

            override fun condition(c: Condition): Condition {
                if (c is AtLeast || c is AtMost) found[0] = true
                return super.condition(c)
            }
        }.value(v)
        return found[0]
    }

    private fun cascadeQuestion(ctx: RuleContext, c: Constraint, ownMoves: List<ProhibitionMovement.Move>, downstream: Set<String>): RefusalFinding {
        val q = downstream.singleOrNull() ?: throw Unsupported("${downstream.size} rules that the rule sets off move the constraint (${downstream.sorted().joinToString(", ")})")
        val qctx = RuleContext(q)
        val sq = qctx.subject ?: throw Unsupported("the rule $q has no single base shape")
        if (ctx.name in writes.unresolvedRules || q in writes.unresolvedRules) throw Unsupported("the rule ${if (ctx.name in writes.unresolvedRules) ctx.name else q} has a write that the tableau cannot resolve")
        if (qctx.decl.trigger.exit) throw Unsupported("the rule $q fires when a record leaves a state or is deleted")
        if (!setsOffInCascade(ctx.name, q)) throw Unsupported("the rule $q is set off only by a later commit of the cascade")
        for (x in cascadeOf(ctx.name) - q) {
            if (setsOffInCascade(x, q)) throw Unsupported("the rule $x, which the cascade of ${ctx.name} also holds, can set off $q at a later commit")
        }
        if (mayRefire(qctx, sq)) throw Unsupported("the rule $q can set itself off again")
        if (writes.creates.any { it.rule == ctx.name && sameShape(sq, it.shapes) }) throw Unsupported("the rule ${ctx.name} creates $sq records, and $q may fire for a created record")

        val allC = movement.moves(c.expanded, c.base) ?: throw Unsupported("the tableau cannot tell which rules move the constraint")
        val ownReal = ownMoves.filterNot { harmless(c, it) }
        val qMoves = allC.filter { it.rule == q && !harmless(c, it) }
        (ownReal + qMoves).firstNotNullOfOrNull { it.unsupported }?.let { throw Unsupported(it) }
        if ((ownReal + qMoves).any { it.kind != ProhibitionMovement.Move.Kind.ASSIGN }) throw Unsupported("a write that creates or deletes records moves the constraint")
        val trigMoves = movement.moves(qctx.trigger)?.filter { it.rule == ctx.name } ?: throw Unsupported("the tableau cannot tell which writes of ${ctx.name} move the trigger of $q")
        trigMoves.firstNotNullOfOrNull { it.unsupported }?.let { throw Unsupported("the trigger of $q reads a written field through another record ($it)") }
        if (trigMoves.any { it.kind != ProhibitionMovement.Move.Kind.ASSIGN }) throw Unsupported("the rule ${ctx.name} creates or deletes records that the trigger of $q reads")

        // The writes of the rule that matter, which must all change one record.
        val written0 = (ownReal + trigMoves).mapNotNull { it.written }.toSet()
        val assigns0 = ctx.body.assigns.filter { Printer.expr(it.item.target) in written0 }
        if (assigns0.isEmpty()) throw Unsupported("the tableau could not match the writes of ${ctx.name} to its body")
        if (assigns0.any { it.inLoop || it.item.filter != null }) throw Unsupported("a write of ${ctx.name} sits inside a for each block or has a filtered left side")
        val prefixes = assigns0.map { Printer.expr(splitTarget(it.item).first) }.distinct()
        if (prefixes.size > 1) throw Unsupported("the rule ${ctx.name} writes fields of several records (${prefixes.joinToString(", ")})")
        val t = ctx.value(splitTarget(assigns0.first().item).first)
        val shapeT = shapeOf(t) ?: throw Unsupported("the record that ${ctx.name} writes is not a plain record")
        if (!sameShape(shapeT, sq)) throw Unsupported("the rule ${ctx.name} writes a $shapeT record, and $q fires for $sq records")
        if (!sameShape(shapeT, c.base)) throw Unsupported("the constraint is about ${c.base} records, and the rule writes a $shapeT record")
        val v0 = linkedMapOf<String, Value>()
        for (a in assigns0) v0[splitTarget(a.item).second] = ctx.value(a.item.value)

        // The writes of the consequence that matter, which must all change the record that the consequence fires for.
        val writtenQ = qMoves.mapNotNull { it.written }.toSet()
        val assignsQ = qctx.body.assigns.filter { Printer.expr(it.item.target) in writtenQ }
        if (assignsQ.isEmpty()) throw Unsupported("the tableau could not match the writes of $q to its body")
        if (assignsQ.any { it.inLoop || it.item.filter != null }) throw Unsupported("a write of $q sits inside a for each block or has a filtered left side")
        if (assignsQ.any { qctx.value(splitTarget(it.item).first) != RecordValue(Subject(sq)) }) throw Unsupported("the rule $q writes a record other than the one it fires for")
        val anchor = Expansion.Substituter(t)
        val vq = linkedMapOf<String, Value>()
        for (a in assignsQ) {
            val v = qctx.value(a.item.value)
            if (readsCollection(v)) throw Unsupported("the rule $q writes a value that reads a collection")
            vq[splitTarget(a.item).second] = anchor.value(v)
        }

        val triggerThen = normalize(anchor.condition(qctx.trigger))
        val triggerNow = normalize(ChangedFields(t, v0).condition(triggerThen))
        val fires = normalize(and(listOf(normalize(Not(triggerThen)), triggerNow)))
        val forbidden = anchor.condition(c.expanded)
        val endWithout = normalize(ChangedFields(t, v0).condition(forbidden))
        val endWith = normalize(ChangedFields(t, v0).condition(ChangedFields(t, vq).condition(forbidden)))
        val planned = assigns0.map { PlannedWrite.Assign(ctx.value(splitTarget(it.item).first), splitTarget(it.item).second, ctx.value(it.item.value)) }
        val reach = Checking(Goal.Forbidden(c.base, c.expanded), planned).reach
        fun ask(parts: List<Condition>, trusted: Boolean): Verdict = try {
            val all = ctx.triggerParts + parts + reach
            askArriving(ctx, all, arriving.facts(ctx.name, all), trusted)
        } catch (e: RuntimeException) {
            Verdict.CouldNotTell("the tableau stopped with an error: ${e.message}")
        }
        val text0 = assigns0.joinToString("; ") { "${Printer.expr(it.item.target)} = ${Printer.expr(it.item.value)}" }
        val write = "the assignment $text0, and the consequence $q"
        fun path(words: String, on: Condition, endsForbidden: Condition) =
            PathAnswer(words, ask(listOf(on, endsForbidden), trusted = false)) { ask(listOf(on, normalize(Not(endsForbidden))), trusted = true) }
        val paths = listOf(
            path("$q does not fire for the written record", normalize(Not(fires)), endWithout),
            path("$q fires for the written record", fires, endWith),
        )
        return if (isScheduled(ctx.decl)) strictOverPaths(ctx, c, write, q, paths) else normalOverPaths(ctx, c, write, q, paths)
    }

    /** One path through a consequence: the words for the path, the answer to "can the end state be forbidden", and the question "can the end state be allowed", asked only when needed. */
    private class PathAnswer(val words: String, val forbidden: Verdict, allowedQuestion: () -> Verdict) {
        val allowed: Verdict by lazy(allowedQuestion)
    }

    private fun exampleOf(v: Verdict.Possible) = v.sketch.example ?: v.sketch.unchecked?.example

    /** Why a path cannot be decided, in words, for the paths whose verdict is neither "possible" nor "contradictory". */
    private fun undecidedWhy(paths: List<Pair<String, Verdict>>): String = paths.filter { it.second !is Verdict.Contradictory }.joinToString(" ") { (path, v) ->
        "On the path where $path, " + when (v) {
            is Verdict.CouldNotTell -> "the tableau stopped: ${v.why}."
            is Verdict.NoClashFound -> "the tableau found no clash but could not show a state, because it does not reason exactly about ${v.opaque.take(3).joinToString("; ")}."
            else -> "the tableau could not decide."
        }
    }

    /** The strict test over the paths: one path that can end in a forbidden state is an error. */
    private fun strictOverPaths(ctx: RuleContext, c: Constraint, write: String, q: String, paths: List<PathAnswer>): RefusalFinding {
        val errors = paths.mapNotNull { p ->
            (p.forbidden as? Verdict.Possible)?.let { found ->
                confirmByRun(ctx, RefusalFinding(ctx.name, c.label, write, RefusalKind.SCHEDULED_ERROR,
                    "The rule names a schedule, so a tick fires the rule with nobody waiting for the answer. A firing for a record that meets the condition of the rule on settled books can end the transaction of the tick in a state " +
                        "that the constraint refuses. The path that does so: ${p.words}, and the rule $q is the only consequence that moves the constraint.",
                    witness = found.sketch.toString(), readState = ctx.readState, witnessExample = exampleOf(found), path = p.words))
            }
        }
        if (errors.isNotEmpty()) return errors.firstOrNull { it.runCheck?.status == CheckOutcome.Status.AGREED } ?: errors.first()
        if (paths.all { it.forbidden is Verdict.Contradictory }) {
            return RefusalFinding(ctx.name, c.label, write, RefusalKind.SAFE,
                "On both paths through the consequence $q, the end state is outside the forbidden configuration: when $q does not fire for the written record, and when $q fires for the written record and writes its own changes.",
                readState = ctx.readState)
        }
        return RefusalFinding(ctx.name, c.label, write, RefusalKind.COULD_NOT_TELL, undecidedWhy(paths.map { it.words to it.forbidden }), readState = ctx.readState)
    }

    /**
     * The normal test over the paths: the rule is an error only when no path can end allowed and some path can end forbidden. When some path can end forbidden and some path
     * can end allowed, the finding is the neutral "refused at the end". The attention class is [Attention.DEPENDS_ON_BOOKS], because the paths go through a consequence.
     */
    private fun normalOverPaths(ctx: RuleContext, c: Constraint, write: String, q: String, paths: List<PathAnswer>): RefusalFinding {
        val forbidden = paths.firstNotNullOfOrNull { p -> (p.forbidden as? Verdict.Possible)?.let { p.words to it } }
        if (forbidden == null) {
            if (paths.all { it.forbidden is Verdict.Contradictory }) {
                return RefusalFinding(ctx.name, c.label, write, RefusalKind.SAFE,
                    "On both paths through the consequence $q, the end state is outside the forbidden configuration: when $q does not fire for the written record, and when $q fires for the written record and writes its own changes.",
                    readState = ctx.readState)
            }
            return RefusalFinding(ctx.name, c.label, write, RefusalKind.COULD_NOT_TELL, undecidedWhy(paths.map { it.words to it.forbidden }), readState = ctx.readState)
        }
        val allowed = paths.firstNotNullOfOrNull { p -> (p.allowed as? Verdict.Possible)?.let { p.words to it } }
        val (forbiddenPath, found) = forbidden
        val example = exampleOf(found)
        val goal = Goal.Forbidden(c.base, c.expanded)
        val (runReport, runCheck) = runWhole(ctx, example, c.label, goal, expectBroken = true)
        val base = RefusalFinding(ctx.name, c.label, write, RefusalKind.REFUSED_AT_END, "", witness = found.sketch.toString(), witnessExample = example, readState = ctx.readState,
            attention = Attention.DEPENDS_ON_BOOKS, path = forbiddenPath, runReport = runReport, runCheck = runCheck)
        if (allowed != null) {
            val (allowedPath, ok) = allowed
            val (complementReport, complementRun) = runWhole(ctx, exampleOf(ok), c.label, goal, expectBroken = false)
            return base.copy(
                reason = "An input that sets off the rule can end the transaction in a state that the constraint refuses: the path where $forbiddenPath. An input that sets off the rule can also end the transaction in an accepted state: the path where $allowedPath. " +
                    "An input of the first kind is refused when the transaction ends, by the constraint. The rule $q is the only consequence that moves the constraint.",
                complementWitness = ok.sketch.toString(), complementRunReport = complementReport, complementRunCheck = complementRun,
            )
        }
        val open = paths.filter { it.allowed !is Verdict.Contradictory }
        if (open.isNotEmpty()) {
            return base.copy(
                reason = "An input that sets off the rule can end the transaction in a state that the constraint refuses: the path where $forbiddenPath. " +
                    "The tableau could not tell whether some firing ends in an accepted state. ${undecidedWhy(open.map { it.words to it.allowed })}",
                someFiringSucceeds = false,
            )
        }
        return withWaiting(ctx, base.copy(
            kind = RefusalKind.ERROR,
            reason = "On every path through the consequence $q, the transaction ends in a state that the constraint refuses, so the rule can never succeed and the spec contradicts itself whatever the input. " +
                "The path that the example takes: $forbiddenPath. The rule $q is the only consequence that moves the constraint.",
        ), moversOfConstraint(c))
    }

    // ── Firings that may still be waiting ───────────────────────────────────

    /**
     * Turns an error into "could not tell" when a firing that may still be waiting to run in the same transaction moves what the constraint reads. Another firing
     * may change the end state back, and the tableau does not follow it. Any other finding stays as it is.
     */
    private fun withWaiting(ctx: RuleContext, f: RefusalFinding, movers: Set<String>): RefusalFinding {
        if (f.kind != RefusalKind.ERROR) return f
        val waiting = waitingFor(ctx.name).intersect(movers).sorted()
        if (waiting.isEmpty()) return f
        return f.copy(
            kind = RefusalKind.COULD_NOT_TELL,
            reason = "Every firing of the rule that the tableau followed ends the transaction in a state that the constraint refuses. However, ${waiting.joinToString(", ")} may still be waiting to run in the same transaction, " +
                "and ${if (waiting.size == 1) "that rule moves" else "those rules move"} what the constraint reads, so the tableau cannot tell whether a later firing changes the state back.",
            witness = null, witnessExample = null, witnessCheck = null, complementCheck = null, runCheck = null, runReport = null,
            complementRunCheck = null, complementRunReport = null, attention = null, inputCondition = null, ranges = emptyList(), complementWitness = null,
        )
    }

    private val waitingCache = HashMap<String, Set<String>>()

    /**
     * The rules that fire on commit and may still have a firing to run after a firing of [rule]. A rule behind `after commit` only starts a transaction of its own
     * from settled books, and nothing waits for the first firing of that transaction. For any other rule, the transaction began with an arrival: an act, a part that arrives with
     * an act, or (when no act reaches the rule) a record that comes from outside Velle. For each arrival whose cascade can reach the rule, every rule of that cascade
     * that is not the rule or one of the rule's own consequences may have a firing still to run: the siblings of the rule, and the siblings of the firings that led to the rule.
     * The approximation also names the rules that led to the rule, which have already run for the record but may run again for another record.
     */
    private fun waitingFor(rule: String): Set<String> = waitingCache.getOrPut(rule) {
        val self = conditions.rules.first { it.name == rule }
        if (!firesOnCommit(self.decl)) return@getOrPut emptySet()
        val subtree = cascadeOf(rule) + rule
        fun cascadeFrom(shapes: Set<String>): Set<String> {
            val roots = conditions.rules.filter { r -> firesOnCommit(r.decl) && r.bases.any { b -> shapes.any { sameShape(it, b) } } }.map { it.name }
            return roots.toSet() + roots.flatMap { cascadeOf(it) }
        }
        val out = linkedSetOf<String>()
        var reached = false
        for (act in model.transients + model.exposed) {
            val reach = cascadeFrom(setOf(act) + model.closureShapes(act))
            if (rule in reach) {
                reached = true
                out += reach - subtree
            }
        }
        if (!reached) out += cascadeFrom(self.bases) - subtree
        out
    }

    private val chainCache = HashMap<String, Set<String>>()
    private val cascadeCache = HashMap<String, Set<String>>()

    /**
     * Like [setsOff], but a rule whose trigger is about a transient act only (or a part that arrives with one) is never set off by the writes of another
     * rule, because such a record exists only in the commit of its arrival. The rule is set off only when [writer] creates records of that shape.
     */
    private fun setsOffInCascade(writer: String, target: String): Boolean {
        val q = conditions.rules.first { it.name == target }
        val subject = q.bases.singleOrNull()
        if (q.bases.isNotEmpty() && q.bases.all { it in model.transients } && !(subject != null && writes.creates.any { it.rule == writer && sameShape(subject, it.shapes) })) {
            return writer in writes.unresolvedRules
        }
        return setsOff(writer, target)
    }

    /** The rules that fire on commit and that the commit of [rule] sets off in the same transaction, and the rules that those set off, without [rule] itself. */
    private fun cascadeOf(rule: String): Set<String> = cascadeCache.getOrPut(rule) {
        val seen = linkedSetOf<String>()
        val queue = ArrayDeque(listOf(rule))
        while (queue.isNotEmpty()) {
            val next = queue.removeFirst()
            for (q in conditions.rules) {
                if (q.name in seen || !firesOnCommit(q.decl) || !setsOffInCascade(next, q.name)) continue
                seen += q.name
                queue += q.name
            }
        }
        seen - rule
    }

    /** The constraint whose proof is running, or null. See [RuleContext.tableau]. */
    private var proving: Constraint? = null

    private val betweenWithout = HashMap<Int, Tableau>()
    private val settledWithout = HashMap<Int, Tableau>()

    private fun betweenCommitsWithout(number: Int) =
        betweenWithout.getOrPut(number) { Tableau(conditions, prohibitionUse = ProhibitionUse.BETWEEN_COMMITS, excludedProhibitions = setOf(number)) }

    private fun settledWithout(number: Int) =
        settledWithout.getOrPut(number) { Tableau(conditions, prohibitionUse = ProhibitionUse.ALL, excludedProhibitions = setOf(number)) }

    /** The rules that the commit of [rule] can set off in the same transaction, and the rules that those set off, without [rule] itself. */
    private fun chainOf(rule: String): Set<String> = chainCache.getOrPut(rule) {
        val seen = linkedSetOf<String>()
        val queue = ArrayDeque(listOf(rule))
        while (queue.isNotEmpty()) {
            val next = queue.removeFirst()
            for (q in conditions.rules) {
                if (q.name in seen || !firesOnCommit(q.decl) || !setsOff(next, q.name)) continue
                seen += q.name
                queue += q.name
            }
        }
        seen - rule
    }

    private fun firesOnCommit(decl: RuleDecl) = decl.preposition != "after" && decl.triggers.all { it == "commit" }

    private val setOffCache = HashMap<Pair<String, String>, Boolean>()

    /** Whether a write of [writer] can bring a record into the condition of [target], or take a record out, in the commit of [writer]. */
    private fun setsOff(writer: String, target: String): Boolean = setOffCache.getOrPut(writer to target) {
        val q = conditions.rules.first { it.name == target }
        if (writer in writes.unresolvedRules) return@getOrPut true
        val subject = q.bases.singleOrNull() ?: return@getOrPut true
        if (writes.creates.any { it.rule == writer && sameShape(subject, it.shapes) }) return@getOrPut true
        if (q.decl.trigger.exit && writes.deletes.any { it.rule == writer && sameShape(subject, it.shapes) }) return@getOrPut true
        val moves = movement.moves(conditions.expanded(q.condition)) ?: return@getOrPut true
        moves.any { it.rule == writer }
    }

    private fun moversOfConstraint(c: Constraint): Set<String> =
        (movement.moves(c.expanded, c.base) ?: emptyList()).map { it.rule }.toSet()

    private fun moversOfReference(holder: velle.HoldingField): Set<String> =
        (writes.assigns.filter { it.field == holder.field && sameShape(holder.shape, it.shapes) }.map { it.rule } +
            writes.deletes.filter { sameShape(holder.shape, it.shapes) }.map { it.rule } +
            writes.unresolvedRules).toSet()

    // ── Advisory: a constraint that the rules already guarantee ─────────────

    /**
     * Finds the constraints that hold in every settled state because of the rules alone. The proof is an induction over the commits of the transactions.
     *
     * - Base: no record of the constrained shape S exists when the system starts. Every record of S then comes from a rule, so S must have a creator,
     *   S must not be an act (the system takes in a kept act from outside), and S must not arrive as a part of an act's closure (which also comes from
     *   outside). A shape that nothing in Velle creates holds records that only the constraints promise, and no rule can speak for those records.
     * - Step: every write of every rule that can move the constraint is safe in the sense of [answer], and that includes the creation of a record of S,
     *   which [ProhibitionMovement.moves] counts when it is given the base shape. The state before the write may meet the constraint, since the step
     *   assumes the constraint there. The state after the write may not, and the proof never states the constraint about the written state: the written
     *   state is described from the state before the write, and a rule that reads a state between commits does not use the constraint at all (see [RuleContext.tableau]).
     *
     * An answer of "could not tell" for any rule, and a write that [ProhibitionMovement] cannot place, gives no advisory and a note.
     */
    private fun findGuaranteed(out: MutableList<GuaranteedConstraint>, notes: MutableList<AdvisoryNote>) {
        val arrivals = model.exposed + model.exposed.flatMap { model.closureShapes(it) }
        for (c in constraints) {
            val shapes = shapesNamed(c.base)
            if (shapes.any { it in model.exposed || it in model.transients || it in arrivals }) continue
            val creators = writes.creates.filter { sameShape(c.base, it.shapes) }.map { it.rule }.distinct()
            if (creators.isEmpty()) continue
            try {
                guarantee(c, creators)?.let { out += it }
            } catch (e: Unsupported) {
                notes += AdvisoryNote(c.label, "${e.message}.".replace("..", "."))
            }
        }
    }

    private fun guarantee(c: Constraint, creators: List<String>): GuaranteedConstraint? {
        val all = movement.moves(c.expanded, c.base) ?: throw Unsupported("The tableau cannot tell which rules move the constraint")
        all.firstOrNull { it.shape == "?" }?.let { throw Unsupported("The rule ${it.rule} has a write that the tableau cannot resolve, and the write may create or change a record") }
        val byRule = all.groupBy { it.rule }
        for (rule in creators) {
            if (byRule[rule].orEmpty().none { it.kind == ProhibitionMovement.Move.Kind.CREATE }) {
                throw Unsupported("The rule $rule creates records of ${c.base}, and the tableau did not place the creation among the writes that move the constraint")
            }
        }
        val steps = mutableListOf<String>()
        val unknown = mutableListOf<String>()
        var broken = false
        val before = proving
        proving = c
        try {
            for ((rule, moves) in byRule) {
                val ctx = RuleContext(rule)
                if (ctx.subject == null) throw Unsupported("The rule $rule has no single base shape")
                val f = answer(ctx, c.label, c, moves)
                when (f.kind) {
                    RefusalKind.SAFE -> steps += "$rule, through ${f.write}: ${f.reason}"
                    RefusalKind.COULD_NOT_TELL -> unknown += "$rule: ${f.reason}"
                    else -> broken = true
                }
            }
        } finally {
            proving = before
        }
        if (broken) return null
        if (unknown.isNotEmpty()) throw Unsupported("The tableau could not decide for every rule that writes records of ${c.base}. ${unknown.joinToString(" ")}")
        return GuaranteedConstraint(c.label, creators, steps)
    }

    // ── Advisory: a refusal that duplicates a constraint ────────────────────

    /**
     * Finds the refusals over a transient act that turn away only acts which would end in a refused state anyway. Take the refusal Q over the act A, a
     * rule R that A sets off when A arrives, and a constraint P that R moves. Q is redundant for R and P when all of these hold, where every question is
     * asked with Q left out of the facts (a refusal that is used as a fact about the act would make every question trivial):
     * 1. An act that breaks Q always sets off R: the forbidden configuration of Q and the negation of the trigger of R cannot hold together.
     * 2. An act that breaks Q always makes R write a state that P refuses: the forbidden configuration of Q, the trigger of R, and a written state
     *    outside the forbidden configuration of P cannot hold together. The state before the write meets every constraint, P included.
     * 3. No rule repairs the state: no other rule that moves P is set off by R, by the rules that R sets off, or by the arrival of A beside R.
     * A question that is not contradictory ends the check quietly. A question that the tableau cannot decide leaves a note.
     * The check also asks whether an act can break Q and set off R at all. When the other refusals already rule such acts out, Q is redundant for a
     * different reason, and the advisory would mislead.
     */
    private fun findDuplicated(out: MutableList<DuplicatedRefusal>, notes: MutableList<AdvisoryNote>) {
        conditions.prohibitions.forEachIndexed { i, p ->
            if (!model.isOverRequestsOnly(p.decl)) return@forEachIndexed
            val act = p.bases.singleOrNull() ?: return@forEachIndexed
            if (model.transientClosureOf[act] != act) return@forEachIndexed
            val number = i + 1
            val label = "$number: ${p.written}"
            val forbidden = conditions.expanded(p.condition)
            if (forbidden.unresolvedReasons().isNotEmpty()) return@forEachIndexed
            val tableau = settledWithout(number)
            val setOff = conditions.rules.filter { it.bases.singleOrNull() == act && firesOnCommit(it.decl) && !it.decl.trigger.exit }
            for (rule in setOff) {
                val ctx = RuleContext(rule.name)
                if (!ctx.booksRead || ctx.subject == null) continue
                for (c in constraints) {
                    val moves = (movement.moves(c.expanded, c.base) ?: continue).filter { it.rule == rule.name && it.shape != "?" }
                    val real = moves.filterNot { harmless(c, it) }
                    if (real.isEmpty()) continue
                    try {
                        duplicate(ctx, number, label, forbidden, tableau, c, real, setOff.map { it.name }, notes)?.let { out += it }
                    } catch (e: Unsupported) {
                        notes += AdvisoryNote("$label, rule ${rule.name}, ${c.label}", "${e.message}.".replace("..", "."))
                    }
                }
            }
        }
    }

    private fun duplicate(
        ctx: RuleContext,
        number: Int,
        label: String,
        forbidden: Condition,
        tableau: Tableau,
        c: Constraint,
        moves: List<ProhibitionMovement.Move>,
        arrivalRules: List<String>,
        notes: MutableList<AdvisoryNote>,
    ): DuplicatedRefusal? {
        val act = ctx.subject!!
        val where = "$label, rule ${ctx.name}, ${c.label}"
        fun ask(parts: List<Condition>, what: String): Boolean? = when (val v = tableau.canAllHold(act, parts)) {
            is Verdict.Contradictory -> true
            is Verdict.Possible -> false
            is Verdict.CouldNotTell -> { notes += AdvisoryNote(where, "The tableau stopped while it checked $what: ${v.why}."); null }
            is Verdict.NoClashFound -> { notes += AdvisoryNote(where, "The tableau found no clash while it checked $what, and could not show a state."); null }
        }
        // 1. An act that breaks the refusal always sets off the rule.
        if (ask(listOf(forbidden, normalize(Not(ctx.trigger))), "that an act which breaks the refusal sets off the rule") != true) return null
        // 2. Such an act always makes the rule write a state that the constraint refuses.
        moves.firstNotNullOfOrNull { it.unsupported }?.let { throw Unsupported(it) }
        val asked = askedForConstraint(ctx, c, moves)
        if (ask(listOf(forbidden) + ctx.triggerParts + normalize(Not(asked.post)), "that the written state breaks the constraint") != true) return null
        // The refusal must also turn away some act, or the refusal is redundant for another reason.
        if (ask(listOf(forbidden) + ctx.triggerParts, "that some act breaks the refusal and sets off the rule") != false) return null
        // 3. No rule repairs the state. Rules that fire beside the rule on the same arrival count, and so do the rules that those set off.
        val movers = moversOfConstraint(c) - ctx.name
        val reached = (arrivalRules + arrivalRules.flatMap { chainOf(it) }).toSet() - ctx.name
        val repair = movers.intersect(reached)
        if (repair.isNotEmpty()) return null
        return DuplicatedRefusal(label, act, ctx.name, c.label, asked.write)
    }
}
