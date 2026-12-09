package conditionsolver.conditions

/**
 * Brings the definition of every refinement name and derived property into the place where the name
 * is used. This is called re-anchoring: the definition is written about its own `this`, so every
 * reference to that `this` is replaced by the record that the name is applied to.
 *
 * The expansion keeps each name as well as adding the definition, because a shared name is the
 * quickest evidence that two conditions mean the same thing. A name that is already being expanded,
 * or that lies deeper than [maxDepth], is left as it is, so the expansion always ends.
 */
class Expansion(private val conditions: Conditions, private val maxDepth: Int = 8) {

    /** The condition with every name expanded and the elements renumbered from 1, depth-first. */
    fun expand(c: Condition): Condition {
        return renumbered(Expander().condition(c))
    }

    /**
     * The condition with its elements numbered 1, 2, 3 ... in order of first appearance. A part taken
     * from the middle of a larger expansion keeps the numbers of the larger tree, so renumber the part
     * on its own before comparing it with a part from another tree.
     */
    fun renumbered(c: Condition): Condition = Renumberer().condition(c)

    /** Expands names while it rewrites a tree. Each call to [expand] uses a fresh instance. */
    private inner class Expander : Rewriter() {
        /** The names that are being expanded right now, outermost first. */
        private val stack = ArrayList<String>()

        /** Gives each substituted definition ids of its own, so no element clashes with another. */
        private var shift = 0

        private fun mayEnter(key: String) = key !in stack && stack.size < maxDepth

        private fun <T> within(key: String, body: () -> T): T {
            stack.add(key)
            try { return body() } finally { stack.removeAt(stack.lastIndex) }
        }

        private fun anchored(definition: Condition, record: Value): Condition =
            Substituter(record, ++shift * SHIFT_STEP).condition(definition)

        private fun anchored(definition: Value, record: Value): Value =
            Substituter(record, ++shift * SHIFT_STEP).value(definition)

        override fun condition(c: Condition): Condition = when {
            c is InRefinement -> refinement(c)
            c is Compare && c.op == CompareOp.EQ -> derivedHolds(c) ?: super.condition(c)
            else -> super.condition(c)
        }

        override fun value(v: Value): Value = if (v is Field && v.derived) derivedValue(v) else super.value(v)

        private fun refinement(c: InRefinement): Condition {
            val definition = conditions.refinement(c.name)?.condition
            val key = "refinement ${c.name}"
            if (definition == null || definition.unresolvedReasons().isNotEmpty() || !mayEnter(key)) {
                return InRefinement(value(c.record), c.name)
            }
            val body = within(key) { condition(anchored(definition, c.record)) }
            return Defined(value(c.record), c.name, body)
        }

        /** The shapes under which the derived property may be stored: the record's shape, then the field's owner. */
        private fun shapesFor(f: Field): List<String> = listOfNotNull(shapeOf(f.of), f.owner).distinct()

        private fun isCaptured(f: Field) = conditions.model.membersOf(f.owner)[f.name]?.captured == true

        private fun derivedFor(f: Field) = shapesFor(f).firstNotNullOfOrNull { conditions.derived(it, f.name) }

        private fun keyOf(f: Field) = "derived ${f.owner}.${f.name}"

        private fun derivedValue(f: Field): Value {
            val plain = super.value(f)
            if (isCaptured(f)) return plain
            val definition = derivedFor(f)?.value
            if (definition == null || definition.unresolvedReasons().isNotEmpty() || !mayEnter(keyOf(f))) return plain
            val body = within(keyOf(f)) { value(anchored(definition, f.of)) }
            return DerivedValue(plain as Field, body)
        }

        private fun derivedHolds(c: Compare): Condition? {
            val f = c.left as? Field ?: return null
            val lit = c.right as? Literal ?: return null
            if (!f.derived || lit.kind != "boolean" || isCaptured(f)) return null
            val definition = derivedFor(f)?.condition ?: return null
            if (definition.unresolvedReasons().isNotEmpty() || !mayEnter(keyOf(f))) return null
            val body = within(keyOf(f)) { condition(anchored(definition, f.of)) }
            val holds = DerivedHolds(super.value(f) as Field, body)
            return if (lit.text == "true") holds else Not(holds)
        }

        private fun shapeOf(v: Value): String? = when (v) {
            is RecordValue -> v.record.shape
            is Field -> v.type.instanceShape()
            else -> null
        }
    }

    /** Replaces every `this` of a definition by [record], and moves the definition's elements up by [offset]. */
    private class Substituter(private val record: Value, private val offset: Int) : Rewriter() {
        override fun value(v: Value): Value =
            if (v is RecordValue && v.record is Subject) record else super.value(v)

        override fun element(e: Element) = Element(e.id + offset, e.shape)
    }

    /** Numbers the elements 1, 2, 3 ... in order of first appearance, keeping one object per element. */
    private class Renumberer : Rewriter() {
        private val numbered = HashMap<Element, Element>()
        override fun element(e: Element) = numbered.getOrPut(e) { Element(numbered.size + 1, e.shape) }
    }

    private companion object {
        /** Larger than the number of elements in any one condition. */
        const val SHIFT_STEP = 10_000
    }
}

/**
 * Rebuilds a condition tree, part by part. A subclass overrides [condition], [value], or [element] to
 * change one kind of part, and calls the parent version to keep rebuilding the parts inside.
 */
internal open class Rewriter {
    open fun element(e: Element): Element = e

    open fun condition(c: Condition): Condition = when (c) {
        Always, Never, is UnresolvedCondition -> c
        is And -> And(c.parts.map { condition(it) })
        is Or -> Or(c.parts.map { condition(it) })
        is Not -> Not(condition(c.inner))
        is Compare -> Compare(c.op, value(c.left), value(c.right))
        is Present -> Present(value(c.value))
        is InRefinement -> InRefinement(value(c.record), c.name)
        is AtLeast -> AtLeast(c.n, collection(c.collection))
        is AtMost -> AtMost(c.n, collection(c.collection))
        is Defined -> Defined(value(c.record), c.name, condition(c.definition))
        is DerivedHolds -> DerivedHolds(value(c.field) as Field, condition(c.definition))
    }

    open fun value(v: Value): Value = when (v) {
        is RecordValue -> if (v.record is Element) RecordValue(element(v.record)) else v
        is Field -> v.copy(of = value(v.of))
        is Count -> Count(collection(v.collection))
        is Sum -> Sum(collection(v.collection), v.field)
        is Arithmetic -> Arithmetic(v.op, value(v.left), value(v.right))
        is Call -> Call(v.name, v.args.map { value(it) })
        is DerivedValue -> DerivedValue(value(v.field) as Field, value(v.definition))
        is Literal, Now, Today, is UnresolvedValue -> v
    }

    fun collection(c: Collection): Collection {
        val source = when (val s = c.source) {
            is Related -> Related(value(s.from), s.relationship)
            is AllOf, is UnresolvedSource -> s
        }
        val element = element(c.element)
        return Collection(source, element, c.where?.let { condition(it) })
    }
}
