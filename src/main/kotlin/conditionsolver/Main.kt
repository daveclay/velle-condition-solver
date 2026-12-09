package conditionsolver

import conditionsolver.conditions.Condition
import conditionsolver.conditions.ConditionPrinter
import conditionsolver.conditions.Conditions
import java.io.File

/**
 * Loads the spec named on the command line and prints every resolved condition that the spec holds.
 * With the flag `--expand`, each condition is printed after its names are replaced by their definitions.
 */
fun main(arguments: Array<String>) {
    val expand = "--expand" in arguments
    val specPath = arguments.firstOrNull { it != "--expand" } ?: "src/test.velle"
    val conditions = Conditions(loadModel(File(specPath)))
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
