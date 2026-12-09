package conditionsolver.conditions

/** Prints resolved conditions as indented text that shows their structure. */
object ConditionPrinter {
    private const val STEP = "  "

    /** The condition as indented lines, starting at the given depth. */
    fun print(condition: Condition, depth: Int = 0): String =
        buildString { lines(condition, depth, this) }.trimEnd()

    private fun lines(c: Condition, depth: Int, out: StringBuilder) {
        val pad = STEP.repeat(depth)
        when (c) {
            is And -> { out.append(pad).append("all of\n"); c.parts.forEach { lines(it, depth + 1, out) } }
            is Or -> { out.append(pad).append("any of\n"); c.parts.forEach { lines(it, depth + 1, out) } }
            is Not -> { out.append(pad).append("not\n"); lines(c.inner, depth + 1, out) }
            is Defined -> {
                out.append(pad).append(value(c.record)).append(" is ").append(c.name).append(", which means:\n")
                lines(c.definition, depth + 1, out)
            }
            is DerivedHolds -> {
                out.append(pad).append(value(c.field)).append(" holds, which means:\n")
                lines(c.definition, depth + 1, out)
            }
            is AtLeast -> collectionLines("at least ${c.n} of", c.collection, depth, out)
            is AtMost -> collectionLines("at most ${c.n} of", c.collection, depth, out)
            else -> out.append(pad).append(inline(c)).append('\n')
        }
    }

    private fun collectionLines(label: String, c: Collection, depth: Int, out: StringBuilder) {
        val pad = STEP.repeat(depth)
        out.append(pad).append(label).append(' ').append(collectionHead(c))
        if (c.where == null) out.append('\n')
        else { out.append(", where\n"); lines(c.where, depth + 1, out) }
    }

    /** The condition on a single line. */
    fun inline(c: Condition): String = when (c) {
        Always -> "always"
        Never -> "never"
        is And -> c.parts.joinToString(" and ", "(", ")") { inline(it) }
        is Or -> c.parts.joinToString(" or ", "(", ")") { inline(it) }
        is Not -> "not ${inline(c.inner)}"
        is Compare -> "${value(c.left)} ${c.op.symbol} ${value(c.right)}"
        is Present -> "${value(c.value)} is some"
        is InRefinement -> "${value(c.record)} is ${c.name}"
        is Defined -> "${value(c.record)} is ${c.name} (which means: ${inline(c.definition)})"
        is DerivedHolds -> "${value(c.field)} holds (which means: ${inline(c.definition)})"
        is AtLeast -> "at least ${c.n} of ${collectionInline(c.collection)}"
        is AtMost -> "at most ${c.n} of ${collectionInline(c.collection)}"
        is UnresolvedCondition -> "UNRESOLVED [${c.written}] (${c.why})"
    }

    fun value(v: Value): String = when (v) {
        is RecordValue -> record(v.record)
        is Field -> "${value(v.of)}.${v.name}${if (v.derived) " (derived)" else ""}"
        is DerivedValue -> "${value(v.field.of)}.${v.field.name} (= ${value(v.definition)})"
        is Literal -> if (v.kind == "text") "\"${v.text}\"" else v.text
        is Count -> "count(${collectionInline(v.collection)})"
        is Sum -> "sum(${collectionInline(v.collection)}${v.field?.let { ", $it" } ?: ""})"
        is Arithmetic -> "(${value(v.left)} ${v.op} ${value(v.right)})"
        is Call -> "${v.name}(${v.args.joinToString(", ") { value(it) }})"
        Now -> "now"
        Today -> "today"
        is UnresolvedValue -> "UNRESOLVED [${v.written}] (${v.why})"
    }

    private fun record(r: RecordRef): String = when (r) {
        is Subject -> "this"
        is Element -> "#${r.id}"
    }

    private fun collectionHead(c: Collection): String = when (val s = c.source) {
        is Related -> {
            val r = s.relationship
            val how = if (r.direction == Direction.BACKWARD) "related to ${value(s.from)} by ${r.declaredOn}.${r.field}"
            else "held by ${value(s.from)} in ${r.declaredOn}.${r.field}"
            "#${c.element.id} ${c.element.shape} $how"
        }
        is AllOf -> "#${c.element.id} every ${s.shape}"
        is UnresolvedSource -> "UNRESOLVED [${s.written}] (${s.why})"
    }

    private fun collectionInline(c: Collection): String =
        collectionHead(c) + (c.where?.let { " where ${inline(it)}" } ?: "")
}
