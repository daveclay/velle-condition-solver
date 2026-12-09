package conditionsolver.conditions

import velle.AggCall
import velle.Binary
import velle.BoolLit
import velle.CollectionExpr
import velle.DecLit
import velle.DurationLit
import velle.EmptyLit
import velle.Expr
import velle.ExistsExpr
import velle.FunCall
import velle.IntLit
import velle.IsExpr
import velle.MemberInfo
import velle.Model
import velle.NoneLit
import velle.NotExpr
import velle.NowLit
import velle.PathExpr
import velle.Printer
import velle.RefAnd
import velle.RefExpr
import velle.RefName
import velle.RefNot
import velle.RefOr
import velle.SetExpr
import velle.ShapeForSource
import velle.TextLit
import velle.TodayLit
import velle.UnaryMinus
import velle.VType
import velle.WalkExpr

/**
 * The place where a record was bound: either the subject (`this`, when [depth] is null) or the element
 * of a collection. For an element, [depth] is the number of collections that enclose the collection's
 * `where`, counting the collection itself. The anchor does not change when the reading place moves,
 * which is why the resolver stores anchors and turns one into an [Element] only at the moment of reading.
 */
private data class Anchor(val depth: Int?, val shape: String)

/** What the resolver knows while it reads one place in a condition. */
private data class Scope(
    val subject: Subject,
    /** The number of collections that enclose the place being read. */
    val depth: Int,
    /** The record whose fields a bare name reads. */
    val current: Anchor,
    val aliases: Map<String, Anchor>,
    /** For a record known to be in a refinement, the refinement whose own members the record may also read. */
    val refined: Map<Anchor, String> = emptyMap(),
) {
    /** The record that [anchor] stands for, as seen from the place that this scope reads. */
    fun record(anchor: Anchor): RecordRef =
        if (anchor.depth == null) Subject(anchor.shape) else Element(depth - anchor.depth, anchor.shape)

    val subjectAnchor: Anchor get() = Anchor(null, subject.shape)
}

private fun newScope(subject: Subject, refinedAs: String? = null): Scope {
    val anchor = Anchor(null, subject.shape)
    return Scope(subject, 0, anchor, emptyMap(), if (refinedAs == null) emptyMap() else mapOf(anchor to refinedAs))
}

/** The outcome of reading a dotted path. */
private sealed interface PathResult
private data class PathValue(val value: Value) : PathResult
private data class PathCollection(val from: Value, val relationship: Relationship) : PathResult
private data class PathFail(val why: String) : PathResult

/**
 * Turns the conditions of a [Model] into resolved conditions. The resolver never throws on a valid
 * spec: a part that it cannot read becomes an unresolved item that keeps the original text.
 */
class ConditionResolver(private val model: Model) {
    private fun known(name: String) = name in model.shapes || name in model.refinements

    /** The base shapes of a refinement expression, without adding any diagnostic to the Model. */
    fun basesOf(expr: RefExpr): Set<String> = when (expr) {
        is RefName -> if (known(expr.name)) model.basesOf(expr.name) else emptySet()
        is RefNot -> basesOf(expr.inner)
        is RefAnd -> basesOf(expr.left) intersect basesOf(expr.right)
        is RefOr -> basesOf(expr.left) + basesOf(expr.right)
    }

    /** Resolves one top-level condition. */
    fun resolve(expr: RefExpr): Condition {
        val written = Printer.refExpr(expr)
        return try {
            normalize(ref(expr, basesOf(expr).singleOrNull()))
        } catch (e: Exception) {
            UnresolvedCondition(written, "internal error: ${e.message}")
        }
    }

    /** Resolves a predicate over a record of [subjectShape], for callers that hold only an expression. */
    fun resolveExpr(expr: Expr, subjectShape: String): Condition {
        return try {
            normalize(condition(expr, newScope(Subject(subjectShape))))
        } catch (e: Exception) {
            UnresolvedCondition(Printer.expr(expr), "internal error: ${e.message}")
        }
    }

    /** Resolves a derived property's expression, with [shape] as the subject: a condition for a boolean property, otherwise a value. */
    fun resolveDerived(shape: String, expr: Expr, boolean: Boolean): Pair<Value?, Condition?> {
        val scope = newScope(Subject(shape), refinedAs = shape)
        return try {
            if (boolean) null to normalize(condition(expr, scope)) else normalizeValue(value(expr, scope)) to null
        } catch (e: Exception) {
            val why = "internal error: ${e.message}"
            if (boolean) null to UnresolvedCondition(Printer.expr(expr), why) else UnresolvedValue(Printer.expr(expr), why) to null
        }
    }

    // ── Refinement expressions ──────────────────────────────────────────────

    private fun ref(expr: RefExpr, defaultBase: String?): Condition = when (expr) {
        is RefAnd -> and(listOf(ref(expr.left, defaultBase), ref(expr.right, defaultBase)))
        is RefOr -> or(listOf(ref(expr.left, defaultBase), ref(expr.right, defaultBase)))
        is RefNot -> Not(ref(expr.inner, defaultBase))
        is RefName -> when {
            expr.name in model.shapes -> {
                expr.where?.let { condition(it, newScope(Subject(expr.name))) } ?: Always
            }
            expr.name in model.refinements -> {
                val subject = Subject(defaultBase ?: model.basesOf(expr.name).singleOrNull() ?: expr.name)
                val scope = newScope(subject, refinedAs = expr.name)
                val where = expr.where?.let { condition(it, scope) } ?: Always
                and(listOf(InRefinement(RecordValue(subject), expr.name), where))
            }
            else -> UnresolvedCondition(Printer.refExpr(expr), "unknown shape or refinement '${expr.name}'")
        }
    }

    // ── Conditions ──────────────────────────────────────────────────────────

    private fun unresolved(e: Expr, why: String) = UnresolvedCondition(Printer.expr(e), why)

    private fun condition(e: Expr, scope: Scope): Condition = when (e) {
        is BoolLit -> if (e.value) Always else Never
        is NotExpr -> {
            val inner = e.inner
            if (inner is Binary && inner.op == "in") membership(inner, scope, negated = true)
            else Not(condition(inner, scope))
        }
        is Binary -> when (e.op) {
            "and" -> and(listOf(condition(e.left, scope), condition(e.right, scope)))
            "or" -> or(listOf(condition(e.left, scope), condition(e.right, scope)))
            "in" -> membership(e, scope, negated = false)
            else -> comparison(e, scope)
        }
        is IsExpr -> isCondition(e, scope)
        is ExistsExpr -> {
            val c = if (e.collection != null) collection(e.collection!!, scope)
            else collection(CollectionExpr(listOf(velle.Binding(ShapeForSource(e.shape!!, e.forExpr!!)))), scope)
            atLeast(1, c)
        }
        is PathExpr -> pathCondition(e, scope)
        else -> unresolved(e, "expression form not handled as a condition")
    }

    private fun pathCondition(e: PathExpr, scope: Scope): Condition {
        if (e.segs.isEmpty() && e.root.first().isUpperCase()) {
            return if (e.root in model.refinements || e.root in model.shapes)
                InRefinement(RecordValue(scope.record(scope.current)), e.root)
            else unresolved(e, "unknown name '${e.root}'")
        }
        return when (val r = path(e, scope)) {
            is PathValue -> Compare(CompareOp.EQ, r.value, Literal("boolean", "true"))
            is PathCollection -> unresolved(e, "a collection used as a condition")
            is PathFail -> unresolved(e, r.why)
        }
    }

    private fun membership(e: Binary, scope: Scope, negated: Boolean): Condition {
        val list = e.right as? velle.ListLit ?: return unresolved(e, "'in' with something other than a list")
        val left = value(e.left, scope)
        val parts = list.items.map { Compare(if (negated) CompareOp.NE else CompareOp.EQ, left, value(it, scope)) }
        return if (negated) and(parts) else or(parts)
    }

    private fun comparison(e: Binary, scope: Scope): Condition {
        val op = CompareOp.of(e.op) ?: return unresolved(e, "operator '${e.op}' is not handled")
        val left = value(e.left, scope)
        val right = value(e.right, scope)
        val countOnLeft = left is Count && right.isInteger()
        val countOnRight = right is Count && left.isInteger()
        return when {
            countOnLeft -> countCompare(op, (left as Count).collection, (right as Literal).text.toLong())
            countOnRight -> countCompare(op.mirrored(), (right as Count).collection, (left as Literal).text.toLong())
            else -> Compare(op, left, right)
        }
    }

    private fun Value.isInteger() = this is Literal && kind == "integer" && text.toLongOrNull() != null

    private fun countCompare(op: CompareOp, c: Collection, k: Long): Condition = when (op) {
        CompareOp.GT -> atLeast(k + 1, c)
        CompareOp.GE -> atLeast(k, c)
        CompareOp.LT -> atMost(k - 1, c)
        CompareOp.LE -> atMost(k, c)
        CompareOp.EQ -> if (k == 0L) atMost(0, c) else and(listOf(atLeast(k, c), atMost(k, c)))
        CompareOp.NE -> if (k == 0L) atLeast(1, c) else or(listOf(atMost(k - 1, c), atLeast(k + 1, c)))
    }

    private fun atLeast(n: Long, c: Collection): Condition = if (n <= 0) Always else AtLeast(n, c)
    private fun atMost(n: Long, c: Collection): Condition = if (n < 0) Never else AtMost(n, c)

    private fun isCondition(e: IsExpr, scope: Scope): Condition = when (e.kind) {
        "none" -> Not(Present(value(e.subject, scope)))
        "some" -> Present(value(e.subject, scope))
        "refinement" -> InRefinement(value(e.subject, scope), e.refinement ?: "?")
        "empty", "notEmpty" -> {
            val subject = e.subject
            val ce = when (subject) {
                is SetExpr -> subject.collection
                is PathExpr -> CollectionExpr(listOf(velle.Binding(subject)))
                else -> null
            }
            val isValue = subject is PathExpr && path(subject, scope) is PathValue
            when {
                ce == null || isValue -> unresolved(e, "emptiness of something that is not a collection of records")
                e.kind == "empty" -> atMost(0, collection(ce, scope))
                else -> atLeast(1, collection(ce, scope))
            }
        }
        else -> unresolved(e, "'is ${e.kind}' is not handled")
    }

    // ── Values ──────────────────────────────────────────────────────────────

    private fun unresolvedValue(e: Expr, why: String) = UnresolvedValue(Printer.expr(e), why)

    private fun value(e: Expr, scope: Scope): Value = when (e) {
        is IntLit -> Literal("integer", e.value.toString())
        is DecLit -> Literal("decimal", e.text)
        is TextLit -> Literal("text", e.value)
        is BoolLit -> Literal("boolean", e.value.toString())
        NoneLit -> Literal("none", "none")
        EmptyLit -> Literal("empty", "empty")
        is DurationLit -> Literal("duration", "${e.amount} ${e.unit}")
        NowLit -> Now
        TodayLit -> Today
        is UnaryMinus -> when (val inner = value(e.inner, scope)) {
            is Literal -> if (inner.kind == "integer" || inner.kind == "decimal") Literal(inner.kind, "-" + inner.text) else Arithmetic("-", Literal("integer", "0"), inner)
            else -> Arithmetic("-", Literal("integer", "0"), inner)
        }
        is Binary ->
            if (e.op in setOf("+", "-", "*", "/", "%")) Arithmetic(e.op, value(e.left, scope), value(e.right, scope))
            else unresolvedValue(e, "operator '${e.op}' in value position")
        is FunCall -> Call(e.name, e.args.map { value(it, scope) })
        is AggCall -> when (e.name) {
            "count" -> Count(collection(e.collection, scope))
            "sum" -> Sum(collection(e.collection, scope), e.field)
            else -> unresolvedValue(e, "'${e.name}' is not handled yet")
        }
        is PathExpr -> when {
            e.segs.isEmpty() && e.root.first().isUpperCase() -> unresolvedValue(e, "a shape name in value position")
            else -> when (val r = path(e, scope)) {
                is PathValue -> r.value
                is PathCollection -> unresolvedValue(e, "a collection in value position")
                is PathFail -> unresolvedValue(e, r.why)
            }
        }
        else -> unresolvedValue(e, "expression form not handled as a value")
    }

    // ── Paths ───────────────────────────────────────────────────────────────

    private fun shapeOf(v: Value): String? = when (v) {
        is RecordValue -> v.record.shape
        is Field -> v.type.instanceShape()
        else -> null
    }

    private fun members(shape: String): Map<String, MemberInfo>? =
        if (known(shape)) model.membersOf(shape) else null

    private fun path(p: PathExpr, scope: Scope): PathResult {
        val baseAnchor: Anchor
        val names: List<String>
        when {
            p.root == "this" -> { baseAnchor = scope.subjectAnchor; names = p.segs.map { it.name } }
            p.root in scope.aliases -> { baseAnchor = scope.aliases.getValue(p.root); names = p.segs.map { it.name } }
            p.root.first().isUpperCase() -> return PathFail("'${p.root}' is a shape name, not a record")
            else -> { baseAnchor = scope.current; names = listOf(p.root) + p.segs.map { it.name } }
        }
        val base: Value = RecordValue(scope.record(baseAnchor))
        if (names.isEmpty()) return PathValue(base)
        var cur: Value = base
        for ((i, name) in names.withIndex()) {
            val shape = shapeOf(cur) ?: return PathFail("'$name' is read from something that is not a record")
            val refinedShape = if (i == 0) scope.refined[baseAnchor] else null
            val info = refinedShape?.let { members(it)?.get(name) } ?: members(shape)?.get(name) ?: return PathFail("'$shape' has no member '$name'")
            val last = i == names.lastIndex
            val rel = relationshipOf(shape, info)
            if (rel != null) {
                return if (last) PathCollection(cur, rel) else PathFail("the path continues past the collection '$name'")
            }
            if (info.type is VType.CollS) return PathFail("'$name' is a collection of values, not of records")
            cur = Field(cur, info.owner, name, info.type, info.derived != null)
        }
        return PathValue(cur)
    }

    private fun relationshipOf(shape: String, info: MemberInfo): Relationship? {
        val inverse = info.inverse
        if (inverse != null) {
            val target = members(inverse.shape)?.get(inverse.field)?.type?.instanceShape() ?: info.owner
            return Relationship(inverse.shape, inverse.field, target, Direction.BACKWARD, inverse.many)
        }
        val type = info.type
        if (type is VType.Coll) return Relationship(info.owner, info.name, type.shape, Direction.FORWARD, true)
        return null
    }

    // ── Collections ─────────────────────────────────────────────────────────

    private fun unresolvedCollection(written: String, why: String) =
        Collection(UnresolvedSource(written, why), "?", null)

    private fun collection(c: CollectionExpr, scope: Scope): Collection {
        val written = Printer.expr(SetExpr(c))
        val binding = c.bindings.singleOrNull() ?: return unresolvedCollection(written, "several bindings in one collection")
        var source: Source
        val elementShape: String
        var sourceRefinement: String? = null
        when (val s = binding.source) {
            is PathExpr ->
                if (s.segs.isEmpty() && s.root.first().isUpperCase()) {
                    if (!known(s.root)) return unresolvedCollection(written, "unknown shape '${s.root}'")
                    source = AllOf(baseOf(s.root)); elementShape = baseOf(s.root); sourceRefinement = s.root.takeIf { it in model.refinements }
                } else when (val r = path(s, scope)) {
                    is PathCollection -> { source = Related(r.from, r.relationship); elementShape = r.relationship.elementShape }
                    is PathValue -> return unresolvedCollection(written, "'${s.root}' is not a collection")
                    is PathFail -> return unresolvedCollection(written, r.why)
                }
            is ShapeForSource -> {
                if (!known(s.shape)) return unresolvedCollection(written, "unknown shape '${s.shape}'")
                val from = value(s.forExpr, scope)
                val fromShape = shapeOf(from) ?: return unresolvedCollection(written, "'for' needs a record")
                val matches = singleFieldPointingAt(s.shape, fromShape)
                if (matches.size != 1) return unresolvedCollection(
                    written,
                    if (matches.isEmpty()) "no field of ${s.shape} points at $fromShape" else "several fields of ${s.shape} point at $fromShape: ${matches.joinToString()}",
                )
                elementShape = baseOf(s.shape)
                sourceRefinement = s.shape.takeIf { it in model.refinements }
                source = Related(from, Relationship(elementShape, matches.single(), fromShape, Direction.BACKWARD, false))
            }
            is WalkExpr -> return unresolvedCollection(written, "walks are not handled yet")
            else -> return unresolvedCollection(written, "collection source not handled")
        }

        // Inside the where, one more collection encloses the place being read, and that collection binds the element.
        val element = Anchor(scope.depth + 1, elementShape)
        val inner = scope.copy(
            depth = scope.depth + 1,
            current = element,
            refined = sourceRefinement?.let { scope.refined + (element to it) } ?: scope.refined,
            aliases = binding.alias?.let { scope.aliases + (it to element) } ?: scope.aliases,
        )
        var conjuncts = c.where?.let { conjunctsOf(it) } ?: emptyList()
        val extra = mutableListOf<Condition>()
        val allOf = source as? AllOf
        if (allOf != null) {
            val base = allOf.shape
            for ((i, conjunct) in conjuncts.withIndex()) {
                val correlated = correlation(conjunct, base, scope, inner) ?: continue
                source = Related(correlated.first, correlated.second)
                conjuncts = conjuncts.filterIndexed { j, _ -> j != i }
                break
            }
        }
        sourceRefinement?.let { extra.add(InRefinement(RecordValue(inner.record(element)), it)) }
        val where = and(extra + conjuncts.map { condition(it, inner) })
        return Collection(source, elementShape, where.takeUnless { it == Always })
    }

    /** The single base shape of a refinement, or the name itself for a base shape or a union. */
    private fun baseOf(name: String): String = if (name in model.refinements) model.basesOf(name).singleOrNull() ?: name else name

    private fun conjunctsOf(e: Expr): List<Expr> =
        if (e is Binary && e.op == "and") conjunctsOf(e.left) + conjunctsOf(e.right) else listOf(e)

    /** The fields of [shape] that point at a record of [target], not counting derived fields or inverses. */
    private fun singleFieldPointingAt(shape: String, target: String): List<String> {
        val targetBases = model.basesOf(target)
        return members(shape).orEmpty().values.filter { m ->
            val t = m.type.instanceShape()
            m.inverse == null && m.derived == null && m.type !is VType.Coll && t != null && known(t) &&
                (t == target || t in targetBases || model.basesOf(t).intersect(targetBases).isNotEmpty())
        }.map { it.name }
    }

    /**
     * Reads a conjunct `f == record` where `f` is a bare to-one field of [shape] and `record` is a
     * record in the outer scope. Returns the record and the backward relationship that it stands for.
     */
    private fun correlation(conjunct: Expr, shape: String, outer: Scope, inner: Scope): Pair<Value, Relationship>? {
        if (conjunct !is Binary || conjunct.op != "==") return null
        for ((fieldSide, otherSide) in listOf(conjunct.left to conjunct.right, conjunct.right to conjunct.left)) {
            if (fieldSide !is PathExpr || fieldSide.segs.isNotEmpty() || otherSide !is PathExpr) continue
            val name = fieldSide.root
            if (name == "this" || name in inner.aliases || name.first().isUpperCase()) continue
            val info = members(shape)?.get(name) ?: continue
            val target = info.type.instanceShape() ?: continue
            if (info.type is VType.Coll || info.inverse != null || info.derived != null) continue
            // A bare name inside the filter reads the filter's element, so only `this` or an enclosing alias reaches the outer scope.
            if (otherSide.root != "this" && otherSide.root !in outer.aliases) continue
            // The other side is read in the outer scope, because the record ends up in Related.from, which sits outside the collection.
            val other = (path(otherSide, outer) as? PathValue)?.value ?: continue
            if (shapeOf(other) == null) continue
            return other to Relationship(shape, name, target, Direction.BACKWARD, false)
        }
        return null
    }

    // ── Smart constructors ──────────────────────────────────────────────────

    private fun and(parts: List<Condition>): Condition {
        val flat = parts.flatMap { if (it is And) it.parts else listOf(it) }.filter { it != Always }
        return when {
            flat.any { it == Never } -> Never
            flat.isEmpty() -> Always
            flat.size == 1 -> flat.single()
            else -> And(flat)
        }
    }

    private fun or(parts: List<Condition>): Condition {
        val flat = parts.flatMap { if (it is Or) it.parts else listOf(it) }.filter { it != Never }
        return when {
            flat.any { it == Always } -> Always
            flat.isEmpty() -> Never
            flat.size == 1 -> flat.single()
            else -> Or(flat)
        }
    }

    // ── Negation normal form ────────────────────────────────────────────────

    private fun normalize(c: Condition): Condition = nnf(c, false)

    private fun nnf(c: Condition, negate: Boolean): Condition = when (c) {
        Always -> if (negate) Never else Always
        Never -> if (negate) Always else Never
        is Not -> nnf(c.inner, !negate)
        is And -> if (negate) or(c.parts.map { nnf(it, true) }) else and(c.parts.map { nnf(it, false) })
        is Or -> if (negate) and(c.parts.map { nnf(it, true) }) else or(c.parts.map { nnf(it, false) })
        is AtLeast -> {
            val coll = normalize(c.collection)
            if (negate) atMost(c.n - 1, coll) else AtLeast(c.n, coll)
        }
        is AtMost -> {
            val coll = normalize(c.collection)
            if (negate) atLeast(c.n + 1, coll) else AtMost(c.n, coll)
        }
        is Compare -> {
            val flat = booleanForm(Compare(c.op, normalize(c.left), normalize(c.right)))
            when {
                flat.isBooleanForm() -> if (negate) Compare(CompareOp.EQ, flat.left, flipped(flat.right as Literal)) else flat
                !negate -> flat
                !mayBeAbsent(flat.left) && !mayBeAbsent(flat.right) -> flat.copy(op = flat.op.negated())
                else -> Not(flat)
            }
        }
        is Present -> if (negate) Not(Present(normalize(c.value))) else Present(normalize(c.value))
        is InRefinement -> if (negate) Not(InRefinement(normalize(c.record), c.name)) else InRefinement(normalize(c.record), c.name)
        is UnresolvedCondition -> if (negate) Not(c) else c
        // Expansion runs after resolution, so these never reach the normalizer; they are kept whole.
        is Defined, is DerivedHolds -> if (negate) Not(c) else c
    }

    private fun isRequiredBoolean(v: Value) = v is Field && v.type == VType.Bool && !mayBeAbsent(v)
    private fun isBooleanLiteral(v: Value) = v is Literal && v.kind == "boolean"
    private fun Compare.isBooleanForm() = op == CompareOp.EQ && isRequiredBoolean(left) && isBooleanLiteral(right)
    private fun flipped(l: Literal) = Literal("boolean", (l.text != "true").toString())

    /** Writes a test of a required boolean field against `true` or `false` as `field == literal`. */
    private fun booleanForm(c: Compare): Compare {
        if (c.op != CompareOp.EQ && c.op != CompareOp.NE) return c
        val (field, lit) = when {
            isRequiredBoolean(c.left) && isBooleanLiteral(c.right) -> c.left to c.right as Literal
            isRequiredBoolean(c.right) && isBooleanLiteral(c.left) -> c.right to c.left as Literal
            else -> return c
        }
        return Compare(CompareOp.EQ, field, if (c.op == CompareOp.EQ) lit else flipped(lit))
    }

    private fun normalize(c: Collection): Collection =
        c.copy(where = c.where?.let { nnf(it, false) }?.takeUnless { it == Always })

    private fun normalizeValue(v: Value): Value = normalize(v)

    private fun normalize(v: Value): Value = when (v) {
        is Count -> Count(normalize(v.collection))
        is Sum -> Sum(normalize(v.collection), v.field)
        is Arithmetic -> Arithmetic(v.op, normalize(v.left), normalize(v.right))
        is Call -> Call(v.name, v.args.map { normalize(it) })
        is Field -> v.copy(of = normalize(v.of))
        is DerivedValue -> v
        else -> v
    }

    /** Whether the value can be missing: an optional field, a path through one, or `none`. */
    private fun mayBeAbsent(v: Value): Boolean = when (v) {
        is Field -> v.type is VType.Optional || mayBeAbsent(v.of)
        is Literal -> v.kind == "none"
        is Arithmetic -> mayBeAbsent(v.left) || mayBeAbsent(v.right)
        is Call -> v.args.any { mayBeAbsent(it) }
        is UnresolvedValue -> true
        is DerivedValue -> mayBeAbsent(v.field)
        is RecordValue, is Count, is Sum, Now, Today -> false
    }
}
