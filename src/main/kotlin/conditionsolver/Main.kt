package conditionsolver

import conditionsolver.conditions.Condition
import conditionsolver.conditions.ConditionPrinter
import conditionsolver.conditions.Conditions
import conditionsolver.tableau.Tableau
import conditionsolver.tableau.lines
import java.io.File

/**
 * Loads the spec named on the command line and prints every resolved condition that the spec holds.
 * With the flag `--expand`, each condition is printed after its names are replaced by their definitions.
 * With the flag `--check`, the program instead asks the tableau whether each refinement and each rule can hold,
 * and prints the verdict for each one.
 * With the flag `--map`, the program maps how the refinements of one spec, or of every example spec, relate to each other.
 */
fun main(arguments: Array<String>) {
    val expand = "--expand" in arguments
    val check = "--check" in arguments
    if ("--map" in arguments) {
        mapRefinements(arguments.firstOrNull { !it.startsWith("--") })
        return
    }
    if ("--compare-readings" in arguments) {
        compareReadings(arguments.firstOrNull { !it.startsWith("--") })
        return
    }
    val specPath = arguments.firstOrNull { !it.startsWith("--") } ?: "src/test.velle"
    val conditions = Conditions(loadModel(File(specPath)))
    if (check) {
        check(conditions, specPath)
        return
    }
    fun show(c: Condition) = ConditionPrinter.print(if (expand) conditions.expanded(c) else c, 1)
    println("${if (expand) "Expanded" else "Resolved"} conditions of $specPath")
    for (r in conditions.refinements) {
        println("\nrefinement ${r.name}, over ${r.bases.joinToString()}")
        println(show(r.condition))
    }
    for (r in conditions.rules) {
        println("\nrule ${r.name}, over ${r.bases.joinToString()}")
        println(show(r.condition))
    }
    for (p in conditions.prohibitions) {
        println("\n${p.keyword}: ${p.written}, over ${p.bases.joinToString()}")
        println(show(p.condition))
    }
}

/** Asks the tableau whether each refinement and each rule of the spec can hold, and prints each answer. */
private fun check(conditions: Conditions, specPath: String) {
    val tableau = Tableau(conditions)
    println("Tableau verdicts for $specPath")
    fun report(label: String, name: String, bases: Set<String>, condition: Condition) {
        println("\n$label $name")
        val shape = bases.firstOrNull()
        if (shape == null) {
            println("  skipped: the condition has no single base shape")
            return
        }
        val verdict = tableau.canHold(shape, conditions.expanded(condition))
        verdict.lines().forEachIndexed { i, line -> println(if (i == 0) "  $line" else line) }
    }
    for (r in conditions.refinements) report("refinement", r.name, r.bases, r.condition)
    for (r in conditions.rules) report("rule", r.name, r.bases, r.condition)
}
