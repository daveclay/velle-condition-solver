package conditionsolver

import java.io.File
import velle.ShapeDecl

/** Loads the spec named on the command line and prints the shapes its Model holds. */
fun main(arguments: Array<String>) {
    val specPath = arguments.firstOrNull() ?: "../velle/examples/orders/orders.velle"
    val model = loadModel(File(specPath))
    val shapes = model.decls.filterIsInstance<ShapeDecl>()
    println("${shapes.size} shapes in $specPath")
    for (shape in shapes) {
        println("  ${shape.name}")
    }
}
