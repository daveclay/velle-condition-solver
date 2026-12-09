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

## Resolved conditions

The package `conditionsolver.conditions` is the first layer of an independent line of thought about
whether a Velle condition can ever hold. The layer reads a `velle.Model` and turns each refinement,
rule, and prohibition into a resolved condition. Every name is looked up once and the answer is
stored, so `exists Payment for this`, `exists (Payment where invoice == this)`, `count(payments) > 0`,
and `payments is not empty` all become the same object. Each element of a collection is named by a relative index: the number of collections that
lie between the place that reads the element and the collection that owns the element. Because
the index never depends on the position inside the whole condition, the same set of records is
equal wherever the set appears. Counts against whole numbers become `AtLeast` and `AtMost`, and negation is pushed inward. A part that the
layer cannot read is kept as an unresolved item with its original text. The layer does not reason
about contradiction yet, and the layer does not use Velle's validation or solver code.

`./gradlew run` prints every resolved condition of `src/test.velle`; pass a spec path to print another.

## Re-anchoring

A reference to a refinement defined elsewhere, such as `invoice is IssuedInvoice`, starts out as a name.
The definition of `IssuedInvoice` is written about its own `this`, so the definition cannot be placed
next to the name as it stands. The class `Expansion` re-anchors the definition: every `this` in the
definition is replaced by the record that the name is applied to, here `this.invoice`, and the result is
stored in a `Defined` node beside the name. Derived properties are treated the same way and become
`DerivedValue` (or `DerivedHolds` for a boolean property). The expansion keeps the name, because a shared
name is the quickest evidence that two conditions mean the same thing, so `RefusedDueChange` and the
negation inside `ApplicableDueChange` expand to equal `Defined` objects. A captured derived property is
left alone, because its value is fixed when the record enters the refinement. A name that is already being
expanded, or that lies deeper than the depth limit (8 by default), stays a plain name, so the expansion
always ends. Each substituted record is shifted by one for every collection that the definition places between
the `this` and the top of the definition, so that the element indices in the record keep pointing at
the same collections. No renumbering is needed afterwards, and the printer shows friendly labels
`#1`, `#2`, ... that it assigns in print order. `Conditions.expanded(condition)`
returns the expanded form, and `./gradlew run --args="--expand <spec>"` prints every condition expanded.
