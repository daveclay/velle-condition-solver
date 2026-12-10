package conditionsolver.map

/** Turns a [SpecMap] into text for the terminal and into Markdown for the reports folder. */
object MapReport {
    private fun plural(n: Int, one: String, many: String = one + "s") = "$n ${if (n == 1) one else many}"

    /** The short paragraph, in plain words, that opens the section of a base shape. */
    fun paragraph(b: BaseMap): String {
        fun pairs(n: Int, singular: String, many: String) = "${plural(n, "pair")} ${if (n == 1) singular else many}"
        val parts = mutableListOf<String>()
        if (b.splits > 0) parts += pairs(b.splits, "splits", "split") + " the ${b.base} records between them"
        if (b.neverOverlaps > 0) parts += pairs(b.neverOverlaps, "never overlaps", "never overlap") + " without covering every record"
        if (b.same > 0) parts += pairs(b.same, "is", "are") + " the same records"
        val alwaysRefinements = b.pairs.filter { it.relationship.isAlways }.map {
            if (it.relationship == Relationship.A_IN_B_STRICTLY || it.relationship == Relationship.A_IN_B_POSSIBLY_SAME) it.a else it.b
        }.distinct().size
        if (alwaysRefinements > 0) parts += "${plural(alwaysRefinements, "refinement")} ${if (alwaysRefinements == 1) "is" else "are"} always ${if (alwaysRefinements == 1) "a case" else "cases"} of another"
        if (b.partly > 0) parts += pairs(b.partly, "partly overlaps", "partly overlap")
        if (b.notSettled > 0) parts += "${plural(b.notSettled, "pair")} ${if (b.notSettled == 1) "is" else "are"} not settled"
        val total = b.refinements.size + b.empty.size
        val head = "${b.base} has ${plural(total, "refinement")}" + if (b.empty.isNotEmpty()) " (${b.empty.size} of them empty)." else "."
        if (parts.isEmpty()) return "$head There are no pairs to compare."
        val body = parts.joinToString(", ").replaceFirstChar { it.uppercase() } + "."
        return "$head $body"
    }

    /** The hierarchy as indented lines. An entry with several parents is expanded under the first one only. */
    fun hierarchyLines(h: Hierarchy): List<String> {
        val lines = mutableListOf<String>()
        val shown = mutableSetOf<String>()
        fun walk(e: HierarchyEntry, depth: Int) {
            val again = !shown.add(e.representative)
            val parentsNote = if (again) " (listed again, a case of several refinements)" else ""
            lines += "  ".repeat(depth) + "- " + e.label + parentsNote
            if (!again) h.children(e).forEach { walk(it, depth + 1) }
        }
        h.roots.forEach { walk(it, 0) }
        return lines
    }

    private fun cell(s: String) = s.replace("|", "\\|").replace("\n", " ")

    /** The evidence of a pair: every proven fact with the tableau's explanation, and every shown fact with a sketch summary. */
    fun evidence(p: PairResult): String {
        val items = listOf(
            "${p.a} and ${p.b} together" to p.both,
            "${p.a} outside ${p.b}" to p.aNotB,
            "${p.b} outside ${p.a}" to p.bNotA,
            "outside both" to p.neither,
        )
        val lines = items.map { (what, ans) ->
            val prefix = when (ans.fact) {
                Fact.IMPOSSIBLE -> "Proven impossible"
                Fact.SHOWN -> "Shown possible"
                Fact.NOT_SETTLED -> "Not settled"
            }
            "$prefix, $what: ${cell(ans.evidence)}"
        }
        // One example for the pair keeps the report short: the first case that a checked example shows.
        val shown = items.firstOrNull { it.second.example != null }
        val example = shown?.let { (what, ans) -> listOf("Example, $what: ${cell(ans.example!!)}") }.orEmpty()
        return (lines + example).joinToString("<br>")
    }

    private fun mermaidId(name: String) = name.replace(Regex("[^A-Za-z0-9_]"), "_")

    /** The Mermaid diagram: arrows for the reduced hierarchy, dashed lines for disjoint pairs. */
    fun mermaid(b: BaseMap): String = buildString {
        appendLine("graph TD")
        val h = b.hierarchy
        for (e in h.entries) appendLine("  ${mermaidId(e.representative)}[\"${e.label}\"]")
        for (e in h.entries) for (p in h.parents[e.representative].orEmpty()) {
            appendLine("  ${mermaidId(e.representative)} --> ${mermaidId(p)}")
        }
        // A disjoint pair of entries is drawn once. A pair is left out when the disjointness of two ancestors already implies it.
        val disjoint = linkedMapOf<Pair<String, String>, Relationship>()
        for (p in b.pairs.filter { it.relationship.isDisjoint }) {
            val x = h.entryOf(p.a)!!.representative
            val y = h.entryOf(p.b)!!.representative
            val key = if (x <= y) x to y else y to x
            if (disjoint[key] != Relationship.SPLIT) disjoint[key] = p.relationship
        }
        for ((key, rel) in disjoint) {
            val ex = h.entries.first { it.representative == key.first }
            val ey = h.entries.first { it.representative == key.second }
            val upX = setOf(ex) + h.ancestors(ex)
            val upY = setOf(ey) + h.ancestors(ey)
            val implied = disjoint.keys.any { (k1, k2) ->
                (k1 to k2) != key &&
                    ((upX.any { it.representative == k1 } && upY.any { it.representative == k2 }) ||
                        (upX.any { it.representative == k2 } && upY.any { it.representative == k1 }))
            }
            if (implied) continue
            appendLine("  ${mermaidId(key.first)} -. ${if (rel == Relationship.SPLIT) "split" else "never overlap"} .- ${mermaidId(key.second)}")
        }
    }.trimEnd()

    /** One line about the closing step, or null when no question reached it. */
    fun closingLine(c: ClosingCounts): String? {
        if (c.tried == 0) return null
        val failures = if (c.failures.isEmpty()) "" else c.failures.entries.joinToString(", ", prefix = ". Failures: ") { "${it.value} x ${it.key}" }
        return "Closing: ${c.tried} questions tried to close collections, ${c.succeeded} ended in a checked example, ${c.failed} did not, " +
            "${c.membersAdded} members were added, ${c.caps} stopped at a cap, ${c.millis} ms$failures."
    }

    /** The Markdown report of one spec. */
    fun markdown(m: SpecMap): String = buildString {
        appendLine("# Refinement map: ${m.spec}")
        appendLine()
        appendLine("The map took ${m.millis} ms, with prohibitions set to ${m.use.word}. Every relationship below is proven by the tableau, or shown by one of the tableau's sketches. Anything else is reported as not settled.")
        closingLine(m.closing)?.let { appendLine(); appendLine(it) }
        for (b in m.bases) {
            appendLine()
            appendLine("## ${b.base}")
            appendLine()
            appendLine(paragraph(b))
            appendLine()
            appendLine("### Hierarchy")
            appendLine()
            val lines = hierarchyLines(b.hierarchy)
            if (lines.isEmpty()) appendLine("There are no refinements to place.") else lines.forEach(::appendLine)
            appendLine()
            appendLine("### Pairs")
            appendLine()
            if (b.pairs.isEmpty()) appendLine("There are no pairs to compare.") else {
                appendLine("| A | B | relationship | evidence |")
                appendLine("|---|---|---|---|")
                for (p in b.pairs) appendLine("| ${p.a} | ${p.b} | ${cell(p.description)} | ${evidence(p)} |")
            }
            appendLine()
            appendLine("### Diagram")
            appendLine()
            appendLine("```mermaid")
            appendLine(mermaid(b))
            appendLine("```")
            if (b.empty.isNotEmpty()) {
                appendLine()
                appendLine("### Empty refinements")
                appendLine()
                appendLine("No record can be in these refinements, so the refinements are left out of the pairs.")
                appendLine()
                for (e in b.empty) appendLine("- ${e.name}: ${e.explanation}")
            }
        }
        if (m.emptyShapes.isNotEmpty()) {
            appendLine()
            appendLine("## Base shapes with no record")
            appendLine()
            appendLine("The prohibitions together forbid every record of these shapes, so no record of the shape can exist at rest.")
            appendLine()
            for (e in m.emptyShapes) appendLine("- ${e.name}: ${e.explanation}")
        }
        if (m.skipped.isNotEmpty()) {
            appendLine()
            appendLine("## Skipped refinements")
            appendLine()
            appendLine("These refinements do not have exactly one base shape, so the map does not compare them.")
            appendLine()
            for (s in m.skipped) appendLine("- ${s.name}: over ${if (s.bases.isEmpty()) "no base shape" else s.bases.sorted().joinToString(" and ")}.")
        }
    }.trimEnd()

    /** The text for the terminal: the paragraph, the hierarchy, and one line for each pair. */
    fun text(m: SpecMap): String = buildString {
        appendLine("Refinement map of ${m.spec} (${m.millis} ms, prohibitions ${m.use.word})")
        closingLine(m.closing)?.let { appendLine(it) }
        for (b in m.bases) {
            appendLine()
            appendLine("${b.base}: ${paragraph(b)}")
            hierarchyLines(b.hierarchy).forEach { appendLine("  $it") }
            for (p in b.pairs) appendLine("  ${p.a} / ${p.b}: ${p.relationship.label}")
            for (e in b.empty) appendLine("  empty: ${e.name}")
        }
        for (s in m.skipped) appendLine("skipped: ${s.name}")
        for (e in m.emptyShapes) appendLine("no record can exist: ${e.name}")
    }.trimEnd()

    /** The Markdown index that lists each spec with its counts. */
    fun index(maps: List<SpecMap>, notLoaded: List<String> = emptyList()): String = buildString {
        appendLine("# Refinement maps of the examples")
        appendLine()
        appendLine("Each row counts the pairs of refinements over one spec, sorted into the relationships that the tableau could settle. Pairs that involve an empty refinement are not counted.")
        appendLine()
        appendLine("| spec | refinements | empty | pairs | same | always a | split | never overlap | partly overlap | not settled | skipped | ms |")
        appendLine("|---|---|---|---|---|---|---|---|---|---|---|---|")
        for (m in maps) appendLine("| [${m.spec}](map-${m.spec}.md) | ${m.refinementCount} | ${m.emptyCount} | ${m.pairCount} | ${m.same} | ${m.always} | ${m.splits} | ${m.neverOverlaps} | ${m.partly} | ${m.notSettled} | ${m.skipped.size} | ${m.millis} |")
        appendLine("| total | ${maps.sumOf { it.refinementCount }} | ${maps.sumOf { it.emptyCount }} | ${maps.sumOf { it.pairCount }} | ${maps.sumOf { it.same }} | ${maps.sumOf { it.always }} | ${maps.sumOf { it.splits }} | ${maps.sumOf { it.neverOverlaps }} | ${maps.sumOf { it.partly }} | ${maps.sumOf { it.notSettled }} | ${maps.sumOf { it.skipped.size }} | ${maps.sumOf { it.millis }} |")
        val closing = maps.map { it.closing }
        appendLine()
        appendLine("Closing step, over every spec: ${closing.sumOf { it.tried }} questions tried to close collections, ${closing.sumOf { it.succeeded }} ended in a checked example, " +
            "${closing.sumOf { it.failed }} did not, ${closing.sumOf { it.membersAdded }} members were added, ${closing.sumOf { it.caps }} questions stopped at a cap, ${closing.sumOf { it.millis }} ms.")
        val failures = closing.flatMap { it.failures.entries }.groupBy({ it.key }, { it.value }).mapValues { it.value.sum() }
        if (failures.isNotEmpty()) appendLine("Failures by reason: " + failures.entries.joinToString(", ") { "${it.value} x ${it.key}" } + ".")
        if (notLoaded.isNotEmpty()) {
            appendLine()
            appendLine("Specs that did not load: ${notLoaded.joinToString("; ")}.")
        }
    }.trimEnd()
}
