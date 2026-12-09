# velle-condition-solver

A place to investigate ideas on Velle's Model, kept apart from the Velle repository.

The project reuses Velle's own parser and Model. The Gradle build includes the Velle checkout at
`../velle` as a build of its own, so Gradle compiles Velle's `:compiler` module from that checkout
and puts the module on this project's classpath. A change on Velle's `main` is picked up at the next
build, and nothing in the Velle repository changes.

`loadModel` in `src/main/kotlin/conditionsolver/LoadSpec.kt` reads a spec file, parses the text with
`velle.Parser.parse`, and resolves the declarations into a `velle.Model`.

- `./gradlew test` runs the tests.
- `./gradlew run --args="../velle/examples/billing/billing.velle"` loads a spec and lists its shapes.
  With no argument, the program loads `../velle/examples/orders/orders.velle`.
