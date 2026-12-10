package conditionsolver

import conditionsolver.conditions.Conditions
import conditionsolver.map.RefusalReport
import conditionsolver.tableau.Refusals
import conditionsolver.tableau.SpecRefusals
import java.io.File

private const val EXAMPLES = "../velle/examples"
private const val REPORTS = "reports"

/**
 * Looks for the rules that can leave a state that a constraint refuses, in one spec or in every spec under the Velle examples when [specPath]
 * is null. Each spec gets `reports/refusals-<specname>.md`. When every example is read, `reports/refusals-index.md` is written as well.
 */
fun findRefusals(specPath: String?) {
    val specs = if (specPath != null) listOf(File(specPath))
    else File(EXAMPLES).walkTopDown().filter { it.extension == "velle" }.sorted().toList()
    val results = mutableListOf<SpecRefusals>()
    val notLoaded = mutableListOf<String>()
    File(REPORTS).mkdirs()
    for (spec in specs) {
        val result = try {
            // The condition layer reads `is held` here, because a deletion is refused while a required reference holds the record.
            Refusals(Conditions(loadModel(spec), readHeld = true)).run(spec.nameWithoutExtension)
        } catch (e: Exception) {
            notLoaded += "${spec.path}: ${e.message?.lineSequence()?.firstOrNull()}"
            continue
        }
        results += result
        File("$REPORTS/refusals-${result.spec}.md").writeText(RefusalReport.markdown(result) + "\n")
        println(RefusalReport.summaryLine(result))
    }
    if (specPath == null) {
        File("$REPORTS/refusals-index.md").writeText(RefusalReport.index(results, notLoaded) + "\n")
        println("Wrote $REPORTS/refusals-index.md.")
    }
    notLoaded.forEach { println("Did not load: $it") }
}
