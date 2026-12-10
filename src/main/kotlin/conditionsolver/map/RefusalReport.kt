package conditionsolver.map

import conditionsolver.tableau.RefusalFinding
import conditionsolver.tableau.RefusalKind
import conditionsolver.tableau.SpecRefusals

/** Turns the [SpecRefusals] of a spec into Markdown for the reports folder. */
object RefusalReport {
    private fun cell(s: String) = s.replace("|", "\\|").replace("\n", " ")

    fun summaryLine(r: SpecRefusals) =
        "${r.spec}: ${r.count(RefusalKind.ERROR)} errors, ${r.count(RefusalKind.MAY_ROLL_BACK)} may roll back, " +
            "${r.count(RefusalKind.COULD_NOT_TELL)} could not tell, ${r.count(RefusalKind.SAFE)} safe, ${r.millis} ms"

    private fun StringBuilder.finding(f: RefusalFinding) {
        appendLine("- **${f.rule}**, through ${f.write}, against ${f.constraint}.")
        appendLine("  ${f.reason}")
        if (f.witness != null) {
            appendLine()
            appendLine("  A state that the tableau found (the state before the write, with the act and the records that the rule reads):")
            appendLine()
            appendLine("  ```")
            f.witness.lines().forEach { appendLine("  $it") }
            appendLine("  ```")
        }
    }

    fun markdown(r: SpecRefusals): String = buildString {
        appendLine("# Refusals: ${r.spec}")
        appendLine()
        appendLine(
            "A constraint is a `never` or a `requires` over a kept shape, and the constraint must hold in the settled state at the end of a transaction. " +
                "A required reference that points at a record also holds that record in place. A rule can write a state that a constraint refuses. " +
                "Velle then rolls the whole transaction back, including the act that started the transaction, and keeps no record of the refusal. " +
                "A prohibition over a transient act is different: Velle checks the prohibition once, when the act arrives, so no rule can break the prohibition. " +
                "For each rule and each constraint that the rule moves, the tableau asked whether the state that the rule writes can meet the forbidden configuration, " +
                "starting from a state that the rule can read with the trigger of the rule holding.",
        )
        appendLine()
        appendLine("## Summary")
        appendLine()
        appendLine("| answer | questions |")
        appendLine("|---|---|")
        for (k in RefusalKind.entries) appendLine("| ${k.word} | ${r.count(k)} |")
        appendLine()
        appendLine("The tableau took ${r.millis} ms.")
        for ((kind, title, intro) in listOf(
            Triple(RefusalKind.ERROR, "Errors", "Each rule below can leave a state that a constraint refuses, and no rule that the rule sets off changes what the constraint reads, so the transaction rolls back."),
            Triple(RefusalKind.MAY_ROLL_BACK, "May roll back", "Each rule below can leave a state that a constraint refuses, and another rule may repair the state in the same transaction. The tableau does not follow the repair."),
            Triple(RefusalKind.COULD_NOT_TELL, "Could not tell", "For each rule below, the tableau could not decide, and the reason says what stopped the tableau."),
        )) {
            appendLine()
            appendLine("## $title")
            appendLine()
            val list = r.findings.filter { it.kind == kind }
            if (list.isEmpty()) appendLine("None.") else {
                appendLine(intro)
                appendLine()
                list.forEach { finding(it) }
            }
        }
        appendLine()
        appendLine("## Safe")
        appendLine()
        val safe = r.findings.filter { it.kind == RefusalKind.SAFE }
        if (safe.isEmpty()) appendLine("None.") else {
            appendLine("For each pair below, the tableau showed that the written state never meets the forbidden configuration, given the state that the rule reads.")
            appendLine()
            appendLine("| rule | constraint | write | state read |")
            appendLine("|---|---|---|---|")
            for (f in safe) appendLine("| ${f.rule} | ${cell(f.constraint)} | ${cell(f.write)} | ${f.readState} |")
        }
        appendLine()
        appendLine("## Constraints that the tableau cannot read")
        appendLine()
        if (r.unreadable.isEmpty()) appendLine("None.") else {
            appendLine("No question was asked about these constraints.")
            appendLine()
            for (s in r.unreadable) appendLine("- ${s.index}: ${s.written}. Left out because ${s.reason}.")
        }
    }.trimEnd()

    fun index(results: List<SpecRefusals>, notLoaded: List<String> = emptyList()): String = buildString {
        appendLine("# Refusals in the examples")
        appendLine()
        appendLine(
            "Each spec was read for the rules that can leave a state that a constraint refuses at the end of a transaction. " +
                "An error means that no rule that the rule sets off changes what the constraint reads. " +
                "A rule that may roll back has such a repairing rule in its chain. " +
                "\"Could not tell\" means that the written state has a form that the tableau does not follow yet, or that the tableau stopped.",
        )
        appendLine()
        appendLine("| spec | errors | may roll back | could not tell | safe | ms |")
        appendLine("|---|---|---|---|---|---|")
        for (r in results) {
            appendLine("| [${r.spec}](refusals-${r.spec}.md) | ${r.count(RefusalKind.ERROR)} | ${r.count(RefusalKind.MAY_ROLL_BACK)} | ${r.count(RefusalKind.COULD_NOT_TELL)} | ${r.count(RefusalKind.SAFE)} | ${r.millis} |")
        }
        fun total(k: RefusalKind) = results.sumOf { it.count(k) }
        appendLine("| total | ${total(RefusalKind.ERROR)} | ${total(RefusalKind.MAY_ROLL_BACK)} | ${total(RefusalKind.COULD_NOT_TELL)} | ${total(RefusalKind.SAFE)} | ${results.sumOf { it.millis }} |")
        val errors = results.flatMap { r -> r.findings.filter { it.kind == RefusalKind.ERROR }.map { r.spec to it } }
        appendLine()
        appendLine("## Every error")
        appendLine()
        if (errors.isEmpty()) appendLine("None.")
        for ((spec, f) in errors) appendLine("- $spec: the rule ${f.rule} against ${f.constraint}.")
        if (notLoaded.isNotEmpty()) {
            appendLine()
            appendLine("Specs that did not load: ${notLoaded.joinToString("; ")}.")
        }
    }.trimEnd()
}
