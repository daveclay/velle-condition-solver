package conditionsolver.conditions

import velle.VType

/*
 * Negation normal form, and the small constructors that keep And, Or, AtLeast, and AtMost tidy.
 * The resolver uses these functions to read a spec, and the tableau uses `negate` to ask what it
 * means for a condition not to hold.
 */

/**
 * The condition that holds exactly when [c] does not hold. The negation is pushed inward, so the
 * result has a [Not] only around a part that cannot be negated further: a presence test, a refinement
 * name, a comparison that may involve a missing value, a [Defined], a [DerivedHolds], or an
 * unresolved part.
 */
fun negate(c: Condition): Condition = nnf(c, true)

internal fun atLeast(n: Long, c: Collection): Condition = if (n <= 0) Always else AtLeast(n, c)
internal fun atMost(n: Long, c: Collection): Condition = if (n < 0) Never else AtMost(n, c)

// ── Smart constructors ──────────────────────────────────────────────────

internal fun and(parts: List<Condition>): Condition {
    val flat = parts.flatMap { if (it is And) it.parts else listOf(it) }.filter { it != Always }
    return when {
        flat.any { it == Never } -> Never
        flat.isEmpty() -> Always
        flat.size == 1 -> flat.single()
        else -> And(flat)
    }
}

internal fun or(parts: List<Condition>): Condition {
    val flat = parts.flatMap { if (it is Or) it.parts else listOf(it) }.filter { it != Never }
    return when {
        flat.any { it == Always } -> Always
        flat.isEmpty() -> Never
        flat.size == 1 -> flat.single()
        else -> Or(flat)
    }
}

// ── Negation normal form ────────────────────────────────────────────────

internal fun normalize(c: Condition): Condition = nnf(c, false)

internal fun nnf(c: Condition, negate: Boolean): Condition = when (c) {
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

internal fun isRequiredBoolean(v: Value) = v is Field && v.type == VType.Bool && !mayBeAbsent(v)
internal fun isBooleanLiteral(v: Value) = v is Literal && v.kind == "boolean"
internal fun Compare.isBooleanForm() = op == CompareOp.EQ && isRequiredBoolean(left) && isBooleanLiteral(right)
internal fun flipped(l: Literal) = Literal("boolean", (l.text != "true").toString())

/** Writes a test of a required boolean field against `true` or `false` as `field == literal`. */
internal fun booleanForm(c: Compare): Compare {
    if (c.op != CompareOp.EQ && c.op != CompareOp.NE) return c
    val (field, lit) = when {
        isRequiredBoolean(c.left) && isBooleanLiteral(c.right) -> c.left to c.right as Literal
        isRequiredBoolean(c.right) && isBooleanLiteral(c.left) -> c.right to c.left as Literal
        else -> return c
    }
    return Compare(CompareOp.EQ, field, if (c.op == CompareOp.EQ) lit else flipped(lit))
}

internal fun normalize(c: Collection): Collection =
    c.copy(where = c.where?.let { nnf(it, false) }?.takeUnless { it == Always })

internal fun normalizeValue(v: Value): Value = normalize(v)

internal fun normalize(v: Value): Value = when (v) {
    is Count -> Count(normalize(v.collection))
    is Sum -> Sum(normalize(v.collection), v.field)
    is Arithmetic -> Arithmetic(v.op, normalize(v.left), normalize(v.right))
    is Call -> Call(v.name, v.args.map { normalize(it) })
    is Field -> v.copy(of = normalize(v.of))
    is DerivedValue -> v
    is Latest -> Latest(normalize(v.collection), v.keys, v.greatest)
    is Conditional -> Conditional(nnf(v.condition, false), normalize(v.then), normalize(v.otherwise))
    else -> v
}

/** Whether the value can be missing: an optional field, a path through one, or `none`. */
internal fun mayBeAbsent(v: Value): Boolean = when (v) {
    is Field -> v.type is VType.Optional || mayBeAbsent(v.of)
    is Literal -> v.kind == "none"
    is Arithmetic -> mayBeAbsent(v.left) || mayBeAbsent(v.right)
    is Call -> v.args.any { mayBeAbsent(it) }
    is UnresolvedValue -> true
    is DerivedValue -> mayBeAbsent(v.field)
    is Latest -> true
    is Conditional -> mayBeAbsent(v.then) || mayBeAbsent(v.otherwise)
    is RecordValue, is Count, is Sum, Now, Today -> false
}
