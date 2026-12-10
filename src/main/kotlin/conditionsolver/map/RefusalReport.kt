package conditionsolver.map

import conditionsolver.tableau.RefusalFinding
import conditionsolver.tableau.RefusalKind
import conditionsolver.tableau.SpecRefusals

/** Turns the [SpecRefusals] of a spec into Markdown for the reports folder. */
object RefusalReport {
    private fun cell(s: String) = s.replace("|", "\\|").replace("\n", " ")

    fun summaryLine(r: SpecRefusals) =
        "${r.spec}: ${r.count(RefusalKind.ERROR)} errors, ${r.count(RefusalKind.MAY_ROLL_BACK)} may roll back, " +
            "${r.count(RefusalKind.COULD_NOT_TELL)} could not tell, ${r.count(RefusalKind.SAFE)} safe, " +
            "${r.guaranteed.size} guaranteed constraints, ${r.duplicated.size} duplicated refusals, ${r.millis} ms"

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
        appendLine("## Advisory: constraints that the rules already guarantee")
        appendLine()
        if (r.guaranteed.isEmpty()) appendLine("None.") else {
            appendLine(
                "Each constraint below holds in every settled state because of the rules alone. Every rule that creates a record of the constrained shape " +
                    "gives the new record values outside the forbidden configuration, and every other write that can move the constraint keeps the record " +
                    "outside the forbidden configuration. The proof never used the constraint itself as a fact about the state after a write. " +
                    "A redundant constraint is not an error. The constraint still keeps the promise if a later change to the rules breaks the guarantee, and the constraint tells a reader of the spec what the author intends. " +
                    "The proof may rest on a refusal at the door, as on every other prohibition that holds before the write, so a constraint and the refusal that the constraint rests on should not both be removed.",
            )
            for (g in r.guaranteed) {
                appendLine()
                appendLine("- **${g.constraint}**")
                appendLine("  Records are created by ${g.creators.joinToString(", ")}.")
                g.steps.forEach { appendLine("  - $it") }
            }
        }
        appendLine()
        appendLine("## Advisory: refusals that duplicate a constraint")
        appendLine()
        if (r.duplicated.isEmpty()) appendLine("None.") else {
            appendLine(
                "Each refusal below turns away only acts that would end in a refused state anyway. For each act that breaks the refusal, the named rule runs when " +
                    "the act arrives, the rule writes a state that the named constraint refuses, and no rule repairs the state, so the transaction would roll back. " +
                    "Keeping the refusal can still be good style, because a refusal at the door gives a clean answer instead of a rollback. " +
                    "The refusal may be the very guard that a guaranteed constraint above rests on, so the refusal and that constraint should not both be removed.",
            )
            for (d in r.duplicated) {
                appendLine()
                appendLine("- **${d.refusal}** over the act ${d.act}: the rule ${d.rule}, through ${d.write}, breaks the constraint ${d.constraint}.")
            }
        }
        appendLine()
        appendLine("## Advisories that the tableau could not decide")
        appendLine()
        if (r.notes.isEmpty()) appendLine("None.") else {
            appendLine("No advisory is reported for the cases below, because the tableau could not tell.")
            appendLine()
            for (n in r.notes) appendLine("- ${n.subject}: ${n.why}")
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
                "\"Could not tell\" means that the written state has a form that the tableau does not follow yet, or that the tableau stopped. " +
                "The last two columns count advisories, which are not errors: a constraint that the rules already guarantee, and a refusal at the door that duplicates a constraint.",
        )
        appendLine()
        appendLine("| spec | errors | may roll back | could not tell | safe | guaranteed constraints | duplicated refusals | ms |")
        appendLine("|---|---|---|---|---|---|---|---|")
        for (r in results) {
            appendLine("| [${r.spec}](refusals-${r.spec}.md) | ${r.count(RefusalKind.ERROR)} | ${r.count(RefusalKind.MAY_ROLL_BACK)} | ${r.count(RefusalKind.COULD_NOT_TELL)} | ${r.count(RefusalKind.SAFE)} | ${r.guaranteed.size} | ${r.duplicated.size} | ${r.millis} |")
        }
        fun total(k: RefusalKind) = results.sumOf { it.count(k) }
        appendLine("| total | ${total(RefusalKind.ERROR)} | ${total(RefusalKind.MAY_ROLL_BACK)} | ${total(RefusalKind.COULD_NOT_TELL)} | ${total(RefusalKind.SAFE)} | ${results.sumOf { it.guaranteed.size }} | ${results.sumOf { it.duplicated.size }} | ${results.sumOf { it.millis }} |")
        val errors = results.flatMap { r -> r.findings.filter { it.kind == RefusalKind.ERROR }.map { r.spec to it } }
        appendLine()
        appendLine("## Every error")
        appendLine()
        if (errors.isEmpty()) appendLine("None.")
        for ((spec, f) in errors) appendLine("- $spec: the rule ${f.rule} against ${f.constraint}.")
        appendLine()
        appendLine("## Every advisory")
        appendLine()
        val advisories = results.flatMap { r ->
            r.guaranteed.map { "- ${r.spec}: the rules already guarantee ${it.constraint}." } +
                r.duplicated.map { "- ${r.spec}: the refusal ${it.refusal} duplicates the constraint ${it.constraint}, through the rule ${it.rule}." }
        }
        if (advisories.isEmpty()) appendLine("None.") else advisories.forEach { appendLine(it) }
        if (notLoaded.isNotEmpty()) {
            appendLine()
            appendLine("Specs that did not load: ${notLoaded.joinToString("; ")}.")
        }
    }.trimEnd()
}
