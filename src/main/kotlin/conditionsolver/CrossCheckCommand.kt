package conditionsolver

import conditionsolver.conditions.Conditions
import conditionsolver.map.RefinementMap
import conditionsolver.tableau.ProhibitionUse
import conditionsolver.tableau.Tableau
import java.io.File

private const val CROSS_CHECK_EXAMPLES = "../velle/examples"

/**
 * Asks the questions of the refinement map, and the question of whether each refinement and each rule can hold, under every setting
 * of the prohibitions, for one spec or for every example spec. Every `Possible` verdict of a branch with no count or sum is turned into
 * an example from the sketch and the witness of the comparisons, and the independent evaluator checks the example. The program prints
 * every verdict that the evaluator disagrees with, together with the example.
 */
fun crossCheck(specPath: String?) {
    val specs = if (specPath != null) listOf(File(specPath))
    else File(CROSS_CHECK_EXAMPLES).walkTopDown().filter { it.extension == "velle" }.sorted().toList()
    var checked = 0
    var closed = 0
    var disagreements = 0
    var unchecked = 0
    val reasons = java.util.TreeMap<String, Int>()
    for (spec in specs) {
        val conditions = try { Conditions(loadModel(spec)) } catch (e: Exception) { continue }
        for (use in ProhibitionUse.entries) {
            val tableau = Tableau(conditions, prohibitionUse = use)
            RefinementMap.build(conditions, spec.nameWithoutExtension, tableau)
            for (r in conditions.refinements) r.bases.singleOrNull()?.let { tableau.canHold(it, conditions.expanded(r.condition)) }
            for (r in conditions.rules) r.bases.singleOrNull()?.let { tableau.canHold(it, conditions.expanded(r.condition)) }
            val s = tableau.stats
            checked += s.exactChecked
            closed += s.closingSucceeded
            disagreements += s.exactDisagreements.size
            unchecked += s.exactUnchecked.size
            s.exactUncheckedWhy.forEach { reasons.merge(it.replace(Regex("record #\\d+|#\\d+|\\bpart \\d+ of the question"), "").replace(Regex("the refinement \\w+"), "the refinement").take(110), 1, Int::plus) }
            println("${spec.nameWithoutExtension} (prohibitions ${use.word}): ${s.questions} questions, ${s.exactChecked} exact Possible verdicts checked, " +
                "${s.closingSucceeded} verdicts closed by an example, ${s.exactDisagreements.size} disagreements, ${s.exactUnchecked.size} unchecked")
            s.exactDisagreements.forEach { println("  DISAGREEMENT: $it") }
        }
    }
    println("Reasons that an exact Possible verdict could not be checked, with counts:")
    reasons.entries.sortedByDescending { it.value }.forEach { println("  ${it.value} x ${it.key}") }
    println("Cross-check: $checked exact Possible verdicts, $closed verdicts closed by an example, $disagreements disagreements (the evaluator says a part is false), $unchecked unchecked (the example could not be built or the evaluator could not decide).")
}
