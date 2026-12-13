# velle-condition-solver

A place to investigate ideas on Velle's Model, kept apart from the Velle repository.

The project is meant to become part of Velle. If this way of checking specs works better than Velle's
current validation, and tells spec authors more, the checks here will be integrated into Velle. Until
that decision, the project stays apart from Velle's current validation code and does not borrow from it.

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

## The tableau

The package `conditionsolver.tableau` decides whether a condition can ever hold. Its question is: "Can one
record meet every one of these conditions?" The class `Tableau` answers by trying to draw a small sketch of the
world in which the condition is true. The sketch is made of placeholder records, such as "an Invoice", "a Payment
of this", and "this.invoice". The tableau never picks a real value for any field. If every attempt to draw the
sketch runs into two requirements that cannot both be true, the condition is contradictory, and the tableau
explains the clash in plain sentences. Pass expanded conditions (`Conditions.expanded`), so that the definition of
each refinement name is in place.

The tableau keeps a label for each placeholder, which lists what must be true of that record. It then applies a
rule to each entry of each label until nothing changes:

- "All of" puts every part into the label.
- "Any of" splits the work into one branch for each part. The tableau tries the branches in order.
- A refinement name adds both the fact "this record is in the refinement" and the refinement's definition. The
  negated name adds the opposite fact and the negated definition. This is how `this.invoice is IssuedInvoice` and
  `not (this.invoice is IssuedInvoice)` meet at the same placeholder and clash.
- "At least n" creates n new placeholders, links them to the record that owns the collection, marks them as
  different from each other, and gives each of them the collection's `where` condition.
- "At most 0" gives every placeholder in the collection the negation of the `where`, including placeholders that
  join the collection later.
- "At most n" decides for each placeholder whether the `where` holds, then, when too many placeholders qualify,
  either reports a clash (if the placeholders are all known to be different) or tries merging two of them.

A field that holds another record is a single link from one placeholder to another, so `this.invoice` always
means the same placeholder. When the field is optional, the tableau first splits the branch in two: one case where the
field is present, and one case where the field is absent. In the absent case there is no placeholder. A requirement
that the absent record is in a refinement clashes, a requirement that the absent record is not in a refinement is
met, a requirement for at least one record in a collection of the absent record clashes, a limit on such a collection
is met, and any other condition that reads through the absent record is kept as a fact that the tableau does not
reason about. A written `mentor is some` or `mentor is none` makes the same decision, so the opposite choice clashes.

A branch closes with a clash when a condition and its opposite are both in one label, when a comparison and its
negated form are both there, when one field must equal two different literals, when `never` is required, when
the comparisons of the branch cannot hold together (see "Linear reasoning about comparisons" below), or when more different records
qualify for a collection than the collection allows.

The answer is one of four verdicts:

- `Contradictory`: every branch clashed. The verdict carries the explanation of the last clash.
- `Possible`: a branch finished, and the branch held only facts that the tableau understands exactly. The verdict carries the sketch.
- `NoClashFound`: a branch finished, but the branch holds facts that the tableau does not understand exactly, such as
  comparisons that involve counts, sums over collections, products of values, or function calls, and unresolved parts. The tableau stores those
  facts, and still uses the comparisons among them to look for clashes, but hidden facts could still make the branch
  impossible. The verdict lists those facts.
- `CouldNotTell`: the search grew past the node limit (200 nodes in a branch by default), past the limit on branches, or past the row limit of the linear reasoning (2000 inequalities by default).

The limits of this version: the tableau does not reason about the content of a text (`contains`, `matches`, `length`), and relates a sum over
a collection to the elements of the collection only through the facts described under "Facts about counts and sums". It does not look at the effects of rules, only at their conditions. Because the tableau never picks values, a
`Possible` verdict says that no clash exists in the structure that the tableau understands, which is weaker
than saying the condition is satisfiable.

### Prohibitions

A `never`, a `requires`, a key (`unique`), and the role gate in an act header (`act A by Administrator`, which means
`A requires actor to be Administrator`) are all prohibitions. Each one is resolved into the forbidden configuration: for
`never (X where c)` the configuration is `X where c`, and for `X requires c` the configuration is `X where not c`. The
resolver negates a requirement itself, instead of using the parser's complement, so that `requires bonus > 0` with an
optional `bonus` forbids a record whose bonus is absent.

Velle checks a prohibition at the end of a transaction, and every sketch that the tableau builds is a record at rest. The
tableau therefore treats a prohibition as a background fact about every record of its shape: for every record of the
prohibition's base shape, the forbidden configuration does not hold. Whenever a node of the sketch has that shape (the
subject, a placeholder that was reached through a field, or an element that "at least n" created, including nodes made
later in the branch), the tableau adds the negation of the expanded prohibition to the node, with `this` replaced by
the node. A node whose shape is a refinement of the base shape, or shares its only base shape, receives the prohibition too,
and a node of any other shape does not. The clash sentences name the prohibition, as in "from the prohibition 1: never
(Shipment where order is CancelledOrder)", and a `Contradictory` verdict lists the numbers of the prohibitions that the
clashes named.

Velle decides the conditions about a shape at a moment when every prohibition about the shape holds. A prohibition over a
transient act is a refusal, which Velle checks once, when the act arrives. A prohibition over a kept shape is a constraint,
which holds at the end of every transaction, including a prohibition that reads other records, such as
`never (PickUp where amountPaid < fill.amountDue)`. The map describes those moments, so the map uses every prohibition. The
only weaker moment lies between two commits inside one transaction, because a rule may change what a prohibition reads, and
the prohibition may then be broken until the transaction ends. The class `Tableau` therefore takes a switch, `ProhibitionUse`:

- `OFF` (`off`): no prohibition is used, and the tableau behaves as before.
- `BETWEEN_COMMITS` (`between`): only the prohibitions that no rule can move are used, which are the facts between two commits
  of a transaction. A prohibition is left out when its expanded condition reads something that a rule in the spec writes,
  creates, or deletes. The condition is expanded first, so a refinement that the prohibition tests, and a derived value that
  the prohibition reads, count through their definitions. A rule moves a prohibition when the rule:
  - assigns a field that the prohibition reads, whether the prohibition reads the field directly, through a path such as
    `fill.amountDue`, as the field that a sum adds up or a `latest` orders by, or as the link that a collection follows. An
    assignment counts the same inside `for each` and `then`, and when it fans out over a collection path, as in
    `this.students.advisor = this.advisor`;
  - creates, or deletes, a record of a shape that the prohibition counts, sums, tests with `exists`, or follows a collection to;
  - deletes a record that the prohibition reaches through a field of another record.

  Two shapes count as the same when they share a base shape, so a rule that creates a record of a refinement moves a prohibition
  about the base shape, and the other way round. The clock does not change inside a transaction, so `now` and `today` move
  nothing. When the tableau cannot tell, the prohibition is treated as movable and left out. The write list comes from
  `RuleWrites.kt`, and the test of one prohibition from `ProhibitionMovement.kt`.
- `ALL` (the default): every prohibition is used. These are the facts in settled states and at the arrival of an act.

A prohibition with no single base shape, or with an unresolved part, is never used. `Tableau.skippedProhibitions` lists the
prohibitions that the chosen setting leaves out, each with the reason. A prohibition can create nodes (the negation of
`not exists ...` asks for an element, and the element is subject to the same prohibition), so the search still ends only
at the node limit; `Tableau.stats` counts the questions in which a branch hit the node limit, and the questions that
ended in `CouldNotTell`. With any prohibition in use, the search also checks the comparisons of a branch before the
branch splits, so that a comparison that already clashes does not grow into a chain of new nodes, and the search tries
"the optional record is absent" before "the optional record is present".

A prohibition adds facts, and a fact that the tableau does not reason about exactly (a derived value, a count) makes a
`Possible` verdict into `NoClashFound`. A refinement pair that was "partly overlap" can therefore become "not settled"
when prohibitions are on, even though nothing new is proven impossible.

`./gradlew run --args="--check <spec> --prohibitions between"` and `--map <spec> --prohibitions off` choose the setting for
those commands (`off`, `between`, or `all`). The refinement map also lists the refinements that no record can be in and the
base shapes that no record can have, because the prohibitions together forbid every record of the shape.
`./gradlew run --args="--compare-prohibitions [spec]"` builds the map under all three settings and writes
`reports/prohibitions-<spec>.md`, plus `reports/prohibitions-index.md` when no spec is named. Each report lists every
refinement pair whose classification differs between settings, with the prohibitions that the proof names, the empty
refinements and shapes, the prohibitions that were left out, the node-limit counts, and the time.

### Linear reasoning about comparisons

Once a branch has no rule left to apply, and again after every merge of two placeholders, the tableau reads the
comparisons that the branch holds and asks whether the comparisons can all be true. The tableau never picks a number
for a field. Instead, the tableau turns each comparison into linear inequalities and decides whether the inequalities can
hold together. The code is in `Linearizer.kt` (reading a value as a sum of terms), `FourierMotzkin.kt` (the solver), and
`ValueAnalysis.kt` (the comparisons of one branch, the explanations, and the question of what counts as exact).

**Reading a value.** Every value is written as a fixed number plus a sum of terms, each term being a coefficient times an
unknown. An unknown is a stored field, a count, a sum over a collection, `now`, `today`, or a value that the reasoning
cannot look inside, such as a product of two fields. The same field of two merged placeholders is one unknown, because
the merge renames the placeholders before the comparisons are read. The reasoning looks through three kinds of
expression: a derived value is replaced by its definition (so `balance > 0` with `balance = total - paid` reads as
`total - paid > 0`); `+`, `-`, and unary minus join terms; and multiplication by a number written in the condition scales
the terms. Division by a number written in the condition also scales the terms, but only when the value divided is not a
whole number, because dividing whole numbers may drop the remainder. Every other division, a product of two values that
are not numbers written in the condition, and `%` stay one unknown that the reasoning cannot look inside. A function
call and an unresolved value are not read at all.

Numbers, dates, date-times, and durations are kept apart. A date minus a date is a duration, a date plus or minus a
duration is a date, and any other mixture means that the comparison is not read. Durations and dates are counted in days
(`30 days` is 30, and `12 hours` is one half), and a date is a whole number of days. An amount of money (the extension
type `Money`) is read as a decimal number.

**The inequalities.** A comparison `a <= b` becomes `b - a >= 0`, a comparison `a < b` becomes `b - a > 0`, and `a == b`
becomes both `a - b >= 0` and `b - a >= 0`. Three facts that are not comparisons also become inequalities when the
unknown appears in some comparison: a count is never negative, "at least n" of a collection means that the count of the
collection is at least n, and "at most n" means that the count is at most n.

**Elimination.** The solver uses Fourier-Motzkin elimination with exact fractions. To remove an unknown, the solver
combines every inequality that bounds the unknown from below with every inequality that bounds the unknown from above.
The combination is strict when either part is strict. After each step, the solver scales every inequality into one
standard form and keeps only the strongest of the inequalities that have the same terms. The solver removes the unknown
with the smallest product of lower bounds times upper bounds first. Each inequality remembers which of the original
facts it came from, so a contradiction can be explained. When no unknown is left, each inequality is a statement about
plain numbers, and the facts are contradictory if one of the statements is false. A contradiction over fractions is a
real contradiction. The solver stops when more than 2000 inequalities are alive at once (the `rowCap` of `Tableau`); the
branch is then closed with the reason as a limit, like the node limit, so a question can end as `CouldNotTell`, and never
as a false `Contradictory`.

**Whole numbers.** The elimination itself works over fractions. A field declared `integer`, a count, and a date are whole
numbers, and the solver tightens an inequality whose unknowns are all whole numbers: it scales the inequality to whole
coefficients with no common factor, and then rounds the fixed number, so that `3 * n > 1` becomes `n >= 1`, and
`n > 5` becomes `n >= 6`. A tightened inequality is still true of every whole-number solution, so a contradiction found
with tightening is real. Fractions alone can still pass a system that has no whole-number solution, and the solver does not
guess: after elimination, the solver looks for a witness. Working backwards through the eliminated unknowns, the solver picks
a value inside the bounds that the earlier choices leave (zero if zero fits, a whole number for a whole-number unknown),
and then checks the witness against every original inequality. If no witness is found, the branch ends as
`NoClashFound` and the verdict lists the reason.

**Not equal.** A comparison `a != b` holds on an absent value, so the reasoning uses `!=` only when both sides are
present. The reasoning splits the comparison into `a < b` and `a > b`, and the facts are contradictory when every
combination of choices is. The reasoning splits at most 6 comparisons of this kind in one branch; any beyond the sixth
are not checked, and the branch cannot then be `Possible`.

**Absent values** come first, as before. Velle's logic has two values: an ordered comparison (`<`, `<=`, `>`, `>=`)
holds only when both sides are present, and `==` does not hold between an absent value and a present one, but `!=` does.
Therefore:

- An ordered comparison adds its inequality even when a side is optional, because the comparison can hold only when both
  sides are present. The same comparison also forces both sides to be present (and, for a derived value, the definition).
- An equality adds its inequalities only when one side is known to be present (a literal, a required value, or a value that
  another comparison forces to be present). Two optional values that nothing else forces to be present might both be
  absent, and two absent values are equal, so the tableau does not link them.
- A `!=` takes part in a clash only when both sides are known to be present.
- A value that must be absent (`bonus is none`) clashes with an ordered comparison on the value, and with an equality
  against a present value.
- A comparison under a `not`, which the resolver keeps when a side may be absent, adds no inequalities.

**Exact comparisons.** A branch is `Possible` only when every comparison is exact and a witness was found. A comparison is
exact when both sides are made only of stored fields, derived values whose definitions are made of stored fields,
literals, `today`, `now`, sums and differences of those, and multiplication by a number written in the condition, and
when an equality does not compare two values that might both be absent. A comparison with a count, a sum over a
collection, a product of two values, a division that the reasoning cannot read, or a derived value that could not be
expanded still feeds the elimination, because a clash found with the comparison is sound, but the comparison stays in the
list of facts that the tableau does not understand exactly: hidden facts, such as how a count relates to the records of
its collection, could still make the branch impossible.

**Explanations.** A clash names the original comparisons that combined, with the part that each one came from. The
solver first drops each fact in turn and keeps the drop when the rest still clash, so the explanation lists a minimal
set of facts. A derived value is printed by its name, and its definition is printed once after the comparisons: "this.paid >=
this.total (from part 1) and this.balance > 0 (from part 2), where this.balance = (this.total - this.paid), cannot hold
together." The common case of one lower limit and one upper limit on a single value has a shorter sentence of its own.

The limits of the linear reasoning: a count is related to its collection only through "at least n" and "at most n", and a
sum is related to the elements only through the facts described next; two different collections of the same records (a
filtered one and an unfiltered one) are related to each other only through the regions that the section "Regions" describes; texts, words, and booleans
are compared by the equality reasoning of the next section; and times of day are ordered but have no arithmetic.

### Equality reasoning about texts, words, and booleans

The linear reasoning reads numbers, dates, and durations. A comparison of two texts says nothing to the linear reasoning, so `Equalities.kt`
reads the comparisons that the linear reasoning leaves alone. A comparison of two literals is also decided at once.

**Two literals.** `foldLiterals` (in `Negation.kt`) answers a comparison of two written values, and the answer replaces the comparison wherever
conditions are put into normal form, so `"new" == "bad"` becomes a condition that can never hold. The same answer is used when the tableau adds a
comparison to a branch, because a substitution (a rule that writes a literal into a field, for example) can leave two literals side by side. Numbers
are compared by value, durations by length, and two texts or two booleans only for equality. A `none` follows the two-valued logic of Velle: `==` holds
between two absent values and fails between an absent value and a present one, and `!=` holds exactly when `==` does not.

**Terms and classes.** A term is a stored text field, a stored field of an enumerated type (`Role is one of "pharmacist", ...`), a stored boolean
field, or a text or boolean literal. For each branch, an equality joins two terms into one class (a union-find), and a disequality is kept in a list.
The same rules about absent values apply as in the linear reasoning: an equality links its sides only when one side is certainly present (and then
both are), and a disequality can clash only when both sides are certainly present, because `!=` holds on an absent value. A comparison under `not`
counts as the opposite comparison once both sides are certainly present. A boolean is never compared with a text, so the two families do not mix.

**Clashes.** A branch closes when one class holds two different literals, when a disequality joins two terms of one class (this covers
`a == b`, `b == c`, `a != c`, and two records that share a key, where the key of a second record is equal to the key of the first and the key is `unique`),
when a class holds a literal that is not a word of the enumerated type of a field, or when the classes that must all differ need more words than the type
has (the two booleans, or the few words of an enumeration, found by a small search). The explanation names the comparisons of a minimal set, after the
set is shrunk by dropping each comparison in turn, as in the linear reasoning.

**Exactness and examples.** A comparison between two such terms is exact when an equality has one side that is certainly present, and a disequality has
a literal side or two sides that are certainly present. A branch whose comparisons are all exact can be `Possible`. The reasoning then picks a value for
each class that has a literal or only a few possible words, and the `ExampleBuilder` uses the choice: equal classes get one value, a class with a literal gets
the literal, a class of an enumeration gets a word that differs from the words of the classes that must differ from it, and every other class gets its own fresh text.
When the classes could be given different words only if an optional value that is not certainly present is present, the branch is not called exact, and the
verdict stays `NoClashFound`. The evaluator confirms the example, and `--cross-check` reports no disagreement.

**What is left out.** The reasoning does not look inside a text: `contains`, `matches`, `startsWith`, `length`, and a function that makes a text are
not terms. An identical call that appears with its opposite in one branch already clashes through the general rule that a condition and its opposite
cannot both hold. The order of two texts is not read, and records are compared by merging nodes, not by this reasoning.

### Facts about counts and sums

The code is in `CollectionFacts.kt`, and the file is the one place where the tableau relates a count or a sum to the
records of a collection. A collection is identified by its structure, so two atoms over equal collections talk about the
same records. For each count that appears, the tableau adds the facts that the count is never negative and meets the "at
least n" and "at most n" conditions of the branch. For each sum `S = sum(c, f)` that appears, the tableau adds facts that
come from limits on the field `f` of the elements.

**Finding the limits.** The class `CollectionBounds` asks the tableau small side questions: "can a record of the element
shape, that meets the parts of the collection's `where` that read only the record's own fields, have `f <= v`?" When the
answer is `Contradictory`, every element counted by the sum has `f > v`. The question has four forms (`f <= v` for a strict
lower limit, `f < v` for a lower limit that may be met, and the two mirrored forms for upper limits). The numbers `v` are zero and
the number literals that the prohibitions about the element shape, and the filter parts, compare with `f`. Whatever prohibitions
the tableau uses (`ProhibitionUse`) also apply to the record in the side question, so a lower limit that comes from
`never (Payment where amount <= 0)` exists under `ALL`, and under `BETWEEN_COMMITS` when no rule assigns `Payment.amount`, and not under `OFF`, while a lower limit that comes from
a filter part such as `payments where amount > 0` exists under every setting. Leaving out a filter part that reads other records only
makes the side question easier to answer "yes", so a `Contradictory` answer stays true for the real collection. The answers are
remembered for each element shape, set of filter parts, and field. A side question that itself reads a sum would need more side
questions, so while one side question is being answered no other is asked, and the nested sum gets no limits: the chain ends, and
the facts are weaker but never false. `Tableau.stats.sideQuestions` counts the side questions.

**Absent values.** An element whose field `f` is absent adds nothing to the sum. Neither the parser nor the Model says what
`sum` does with an absent value, so this reading is an assumption of the tableau. When a limit was found for an optional
field and the side questions cannot show that the field is present, a positive lower limit is replaced by zero (and a
negative upper limit by zero), because an element without the field adds zero.

**The facts.** With the lower limit `lo` and the upper limit `hi`, the tableau adds `S >= lo * count(c)` and
`S <= hi * count(c)`, where `count(c)` is the count atom of the same collection (made when no comparison mentions the count).
The facts are never strict, even when the limit is strict, because an empty collection adds up to exactly zero. Together the two
facts say that an empty collection adds up to zero, so `count(payments) == 0` with `sum(payments, amount) > 0` is a clash when
both limits are known. Strictness comes from the elements that the sketch holds: when the branch has `n` records that are
known to be members of the collection (they meet the `where`), and that are known to be different from each other, for
example the records that an "at least n" rule made, the tableau also adds `S - f(e_1) - ... - f(e_n) >= lo * (count - n)`
and the matching upper fact. The comparisons that the branch holds about each `f(e_i)`, such as `f > 0` from a prohibition, then
turn the result strict, so `count(payments) >= 1` with `sum(payments, amount) <= 0` is a clash when every amount must be above zero.
The element facts are added only when the field is certainly present.

**Examples make sums possible.** The facts alone only strengthen `Contradictory` answers. A branch that reads a count or a sum
becomes `Possible` only through the closing step that the next section describes.

The section "Regions" below describes the facts that relate two collections of the same records, such as `count(c where p) <=
count(c)`. `CollectionFacts.addTo` asks the regions for those facts after the facts of this section.

`Tableau` takes the parameter `useSumFacts` (true by default) so that the behaviour without the sum facts can be compared.

`./gradlew run --args="--check <spec>"` asks the tableau about every refinement and every rule of a spec, and
prints the verdict, with the explanation or the sketch, for each.

### Regions

The code is in `Regions.kt`, and `CollectionFacts.addTo` calls the code after the facts of the previous section. The design
and the reasons for the design are in `notes/filtered-collections.md`.

**The idea.** Take the records that one collection source leads to, for example every `Fill` related to one `Prescription`, or
every record of one shape. A branch may count or sum those records under several filters at once: `count(fills where
ConsumingFill)`, `count(fills where fillNumber <= this.fillNumber)`, and `count(fills)`. The tableau groups the count atoms, the
sum atoms, and the "at least n" and "at most n" entries of the branch by the source of the collection, and ignores the filter
when the tableau groups them. The source is read through the merges of the branch, so two spellings of the same related record
land in the same group. Inside one group, the tableau collects the distinct filters (an unfiltered collection has no filter).
With `k` distinct filters, every record of the source falls into one of `2^k` regions, one for each way of meeting some of the
filters and failing the others.

**The unknowns and the facts.** Each region gets a count that is a whole number and is not negative. A count over the records is
the total of the regions that meet the filter of the count, and the count with no filter is the total of all the regions. An
"at least n" or "at most n" entry limits the total of the regions inside its filter in the same way. Fourier–Motzkin elimination
then removes the region unknowns and leaves the facts between the counts that the comparisons read. The subset fact `count(c
where p) <= count(c)`, the partition fact `count(c where p) + count(c where not p) == count(c)`, and the fact about three filters
that never overlap all follow without a special rule for each.

**Empty regions.** A region is empty when no record of the element shape can meet its combination of filters. The tableau
shows that in two ways. First, when one filter repeats every part of another filter, a record that meets the first filter and fails
the second cannot exist. Second, the tableau asks a side question, through the same `CollectionBounds` machinery that finds limits
for sums, about one record of the element shape that meets the combination, under the prohibitions that are in use. The question
uses only the parts of each filter that read the element and the records that the element leads to (its fields, its own
collections, and the refinements that the element is tested against). A part that reads an outer record (the record that the
collection belongs to, an outer element, or `this` of an enclosing question) is left out. Leaving a part out only makes the
question easier to answer "yes", so an answer of `Contradictory` is a sound proof that the region is empty. The negation of a
filter is used only when every part of the filter is readable, because a record that fails a part that was left out may still meet
every part that was kept. The answers are remembered for each element shape and each set of parts, and the same guard that stops
nested side questions for sums stops nested side questions for regions. One main question may ask at most 400 region side
questions; when the number runs out, the regions that are left stay unconstrained, which is sound. A region that is shown empty has
no unknown of its own: the rows that would have counted the region name the fact "this region is empty" as part of their origin,
so an explanation of a clash that used such a row names the fact and the prohibitions behind the fact.

**Sums.** Each region also gets a total for each summed field. The total of the region is limited by the number of records in
the region times the limits that a side question proves for the records of the region, found with the same bound search that
the previous section describes, but asked about the region instead of the whole collection. A sum over the records is the total of
the sums of the regions inside its filter. So `sum(c where p, f) <= sum(c, f)` follows when `f` is never negative for the records
that fail `p`, and the fact is not provable when a record outside the filter may have a negative `f`. A region that has no limit
on one side could still hold a total while the region holds no record, so the elimination is asked directly: for each such region,
the tableau checks whether the other facts allow even one record in the region. When the facts allow none, the total of the region
is zero, and the new fact lists the facts that were used as its origin. The check reads only the rows that share an unknown with
the region, and the check never splits a `!=`.

**Records that the branch already holds.** The sketch may already hold records that are certainly in the collection: records that
an "at least n" rule made, and records of the element shape whose relationship field points at the owner of the collection. The
subject of a question counts too, when the subject is such a record, as in pharmacy's `Fill requires fillNumber == count(prescription.fills
where fillNumber <= this.fillNumber)`. For each such record, the tableau finds the regions that agree with what the branch has
decided about the record's filters. A filter is decided to hold when the branch holds the filter on the record, decided to fail when the
branch holds the negation, and decided to hold when the filter compares a present value with itself (the record is `this`, so
`x.fillNumber <= this.fillNumber` holds). The tableau never splits the branch to decide a filter, so an open filter allows both
sides. For a set `S` of regions, the total of the regions in `S` is at least the number of records that are known to be different
from each other and whose own regions all lie in `S`. The tableau adds that fact for the set of each record and for the union of
two such sets. These facts make `count(owner.items where seq <= this.seq) >= 1` for an item that counts itself.

**The cap.** A group with more than six distinct filters would need more than 64 regions. Such a group gets only the pairwise
facts instead: `count(c where p) <= count(c)` for each filter, and the matching sum fact when every record has a field that is not
negative (or not positive), with the explanation "every record in the filtered collection is in the whole collection".
`Tableau.stats.regions` counts the groups, the largest number of filters, the side questions, the regions shown empty, the
groups over the cap, and the times that the elimination went past the row limit with the region facts. In the last case, the branch
is checked again without the region facts, which is sound, so the region facts never turn an answer into "limit reached".

**What the facts do not do.** Every region fact is true of every real set of records, so the facts only remove branches that cannot
hold. The facts never make a branch possible, and a closed branch (which states every count and sum exactly) does not use them.
The "possible" side stays with the closing step.

### Closing the collections and checking an example

A branch that reads a count or a sum is shown possible only by building a finite example and checking the example with an
independent evaluator. This step is `Closer` in `Closing.kt`. It runs only for a branch that is otherwise exact, and the verdict
stays `NoClashFound` (with the reason in `NoClashFound.closing`) whenever any step fails.

1. **Close.** The collections that the branch reads are treated as complete. For every member of a read collection, the branch
   decides by branching whether the member meets the `where` or does not. Optional links that a read value passes through are made
   present. Two records that the branch says are equal are merged into one node.
2. **Solve.** Each count becomes the exact number of qualifying members, and each sum becomes the linear total of the element
   field over those members. The rows join the Fourier-Motzkin elimination, which gives a witness. A product of two unknowns is
   made linear by pinning one factor to 1, 2, or 3, one variant after the other.
3. **Build.** `ExampleBuilder` turns every node of the branch into a record, with numbers from the witness, fresh texts, enum
   words that avoid the ruled-out literals, and a concrete shape for each union node.
4. **Check.** `Evaluator` (in `Evaluator.kt`) evaluates the question and every prohibition in use for every record. The evaluator
   shares no reasoning with the tableau and is three-valued: `null` means "cannot evaluate", and `null` never counts as success.
   Only an example that passes makes the verdict `Possible`, and the `Sketch` then prints the example.

**Iterative deepening.** When the closed collections cannot meet the comparisons, the tableau adds one, then two, then three extra
members per question and tries again. Caps (`MAX_EXTRA_MEMBERS`, `MAX_CLOSING_BRANCHES`, `CLOSING_NODE_CAP`) end the search, and a
cap never gives `Contradictory`; the answer stays `NoClashFound`. Nested collections are closed by the same steps. The
constructor argument `closeCollections = false` turns the whole step off.

**Soundness fixes found by the cross-check.** The command `--cross-check [spec]` runs the evaluator on the example of every branch
that the earlier code called exactly possible. The first run showed disagreements that were real bugs in the tableau: members of a
union or taken-shape collection were ignored (`Branch.holdsRecordsOf` now reads them), a node could be in two disjoint union
shapes or in none of them (`unionClash`), and prohibitions were not applied to nodes made late in the search. The last run
reports 4759 exact `Possible` verdicts, 2514 of them closed by an example, 0 disagreements, and 2 that could not be checked.

The map reports print one checked example per pair, and a line with the closing statistics for each spec.

## Parts that the resolver cannot read never give `Possible`

An unresolved condition, an unresolved value, and an unresolved collection source stand for a meaning that the resolver could not
read. The expansion also leaves two other things in a shape that looks ordinary: a membership test `x is R` stays a bare name when the
definition of `R` holds an unresolved part, and a derived property stays a plain field when the definition of the property holds
an unresolved part. A bare name looks like a fact that the tableau understands, so an earlier version called a branch `Possible` when
the branch asserted `this is AllergyConflict`, although the real meaning of `AllergyConflict` might have no member at all. The class
`UnresolvedParts` (in `UnresolvedParts.kt`) finds all of these. A branch that asserts a part of this kind, or the opposite of the
part, now ends as `NoClashFound`, and the sentence of the blocker names the unread part and the reason. The only way to reach `Possible`
is a closing step whose example the evaluator checks, and the evaluator refuses to decide an unresolved part. The change moved 415 of
the 4330 exact `Possible` verdicts to `NoClashFound`, and 23 refinement pairs from a classification to "not settled".

## Three more forms of expression

**`latest(C by f)` and `first(C by f)`.** The resolver reads a selection as the value `Latest(collection, keys, greatest)`, and a field
read after the selection (`latest(...).outcome`) is a `Field` whose owner is the selection. A selection stands for a record that is
absent when the collection is empty. The tableau treats the selection like an optional link: the first time a condition reads the
selection, the branch splits into "the selection finds no record" and "the selection finds a record". In the first case the
collection must be empty, and any comparison on a value read through the selection fails (an ordered comparison and `==` against a
present value cannot hold, and `!=` against a present value holds). In the second case the branch makes one node for the
selection, puts the node in the collection, gives the node the filter of the collection, and adds "at most 0 of the collection where the
key is greater than the key of the node", written with the node as a placeholder so that the element numbering needs no shift (ties on
the first key are broken by the later keys, and `first` uses "less than"). The selection is deterministic, so the branch keeps the
node under the selection written with every record as a node, and every later read of the same selection (through a derived property
or written out) leads to the same node. Two reads that disagree, such as `latest(...).outcome == "approved"` together with
`latest(...).outcome == "declined"`, are a clash. A merge of two records renames the keys, and two selections that become equal lead to one node.
Whether a selection can tie is left to a separate check of the spec. The tableau assumes nothing about ties beyond "the same
selection is always the same record", so the answers hold however ties are settled, and the example builder makes every other
member strictly behind the selected record (the step `addStrictOrders`), so the examples never contain a tie. The evaluator reads the selection directly from
the records of the example: it returns null when records tie on every key and differ in the field that is read. See `TODO.md`.

**`if c then a else b` as a value.** The resolver reads the form as `Conditional(condition, then, otherwise)`, and a conditional that is
itself a condition as `(c and a) or (not c and b)`. The class `Lowering` splits every comparison that reads a conditional value before
the tableau sees the comparison: `x < (if c then a else b)` becomes `(c and x < a) or (not c and x < b)`. The conditional may sit inside
arithmetic, inside a derived value, or behind a field, because the split replaces the conditional wherever the conditional appears in the
comparison. A comparison under `not` is split first and negated afterwards, which keeps the negation right for values that may be absent. The
tableau lowers the conditions of a question and the negated prohibitions, and the evaluator reads the original conditions and
evaluates the condition and then the chosen arm.

**A collection with several bindings.** `exists`, `not exists`, `is empty`, and `is not empty` over `X as a, Y as b where p` are read by
nesting: at least 1 of X such that at least 1 of Y meets p. Every source is read from the place outside the first collection, and p reads both
aliases through the relative element numbering. A count or a sum over several bindings counts pairs, and stays unresolved with
the reason "several bindings in one collection: a count or a sum over pairs is not read".

Three smaller changes came with these forms. The tableau now makes one node of two records that an equality says are equal. A comparison
of a value with itself is dropped (`==`) or is a clash (`!=`). A derived value is compared as its definition, so
`this.outcome == "approved"` and a direct read of the same `latest` meet at one fact. A comparison under `not` is read as the opposite
comparison when both sides are known to be present. The example builder also writes numbers with 34 digits, so that a fraction such as
one twelfth is the same number in the example as in the evaluator.

The tests of these forms are in `ExpressionFormsTest.kt`.

## Comparing the two readings of a membership test on an absent record

`TODO.md` describes two readings of `x is R` when the record `x` is absent. The `Tableau` takes a parameter,
`absentMembership`, that chooses between them: `NOT_IN_ANY` is reading 1 (the default), and `FAILS_EITHER_WAY` is
reading 2. `./gradlew run --args="--compare-readings"` asks, for every refinement and rule that has one base shape and
a membership test on an optional record path, whether a record with that path absent can meet the condition under each
reading. The flag accepts one spec path, or no path to mean every spec under `../velle/examples`. The program prints a
report and writes the same report as Markdown to `reports/readings-comparison.md`. The report lists the pairs whose
verdict differs, the pairs whose verdict is the same, and the tests that are not checked because they read an element
of a collection.

## Rules that can leave a refused state, and rules that always do

`--refusals [spec] [--all-inputs]` asks, for each rule and each constraint that the rule moves, whether the rule can leave a state that the constraint refuses
at the end of the transaction, and then whether the rule can also leave a state that the constraint accepts. A constraint is a `never` or a `requires` over a kept shape, and a required `one` reference that holds a record
is a constraint of the same kind. Velle rolls the whole transaction back when a constraint fails, and keeps no record of the refusal. A
prohibition over a transient act is a refusal that Velle checks once, when the act arrives, so no rule can break a refusal, and the
prohibition is only a fact that the rule may use. A spec is invalid only when the spec contradicts itself whatever the input, so the report calls a rule an
error only when every firing of the rule leaves a refused state. An input that is refused when the transaction ends instead of at the door is not an error either, because whether that matters depends on what the author wanted, so
the report sorts such inputs by what the author probably expected (see "Which refused inputs the report shows by default" below). Each spec gets `reports/refusals-<spec>.md`, and the run over every example also writes
`reports/refusals-index.md`. The run over every example reads the Velle examples and the `examples/` folder of this project. With the flag `--all-inputs`, the files get the suffix
`-all-inputs`, so that the default reports stay as they are.

**The witness rule.** A false alarm is worse than "not checked", so an error must be certain. The tableau reasons about books that meet the shapes and the prohibitions and nothing more, and
such books may be a state that no act and no rule can produce. After the tableau has answered, the checker therefore runs the witness search (`tableau/WitnessSearch.kt`) for every finding of the kind error or scheduled error.
The search looks for a witness: a sequence of transactions that starts from empty books and that concrete runs (`TransactionRun` and the independent evaluator, never the tableau) carry to a state from which the start of the finding
ends forbidden. A finding that has a witness stays an error, and the report shows the witness as the proof. A finding without a witness becomes "could not tell", and the reason names what stopped the search (the limit on steps, time, or states, or the reason that the
search could not run), so an author sees that the checker suspected an error and could not confirm it. For an error, the proof of the tableau that every firing ends forbidden stays the basis, and the witness adds the certainty that a firing can happen. Inputs that are refused
at the end keep their kind, and when the search finds a witness for one, the report shows the witness (for the inputs that the report lists). The search spends at most 8 steps and 10 seconds on each finding, and the flags `--witness-steps N` and `--witness-seconds N` change the limits. The report
names the total time that the searches added for the spec, and `--no-witness` turns the rule off and gives the answers of the tableau alone. `--refusals --witness [path]` prints the raw search result for every finding, with no report. `--refusals --cross-check` runs without the witness rule, because the cross-check compares the tableau with the evaluator.

An act that names an actor (`act HireStaff by Administrator`, `by Staff as filledBy`) carries the actor as a field that holds a record of the named shape. The search picks the record from the books, offers only records inside the named refinement, and checks the requirement of the
header at the door like any other refusal. The actors must be reachable: the acts and rules of the spec create them. A record is seeded from outside the spec only where the Reference allows it: a shape that no act and no rule creates, and the first actor of a shape that only an actor of the same shape can create (the first administrator of a system whose hiring act is gated on an administrator,
"seeded by the engineer outside the trust boundary", Reference section 22, "The actor"). The measurements are in `notes/witness-measurement.md`.

**Facts that the rules keep together.** Some answers stay "could not tell" because the tableau reads the books that meet the shapes and the prohibitions, and such books can include a state that no rule produces, such as a member who is not delinquent and yet holds an open flag. When an answer is left that a fact about the books could change, the checker (`tableau/InvariantFacts.kt`) looks for candidate prohibitions that no constraint states, and tries to prove each by induction over transactions. Empty books, and every record that can arrive from outside the spec, must meet the candidate. Then, assuming that the books at the start of a transaction meet every real prohibition and every surviving candidate, every way that a transaction can start (an act, a tick, an `after commit` firing, a deletion) must end outside the candidate; the existing refusal analysis is the induction step. A candidate that fails is dropped and the rest are tried again. A candidate that reads `today` or `now`, or that gets "could not tell" for any start, is not proven. A fact that every single commit also keeps is used between commits as well; any other fact holds only at settled books. A proven fact is used only as a fact about the books that start a transaction, in the refusal analysis and the write-gate check, and never in the map or the advisories. The report has a section "Facts proven from the rules" with the reason for each fact and for each candidate that was not proven. The search for facts stops after 20 seconds for a spec.

The code is `tableau/Refusals.kt`. Each question has two parts, both written about the record that the rule is about: the trigger of the rule
holds, and the state that the rule writes meets the forbidden configuration of the constraint. When that question is possible, a second question
asks the complement: the trigger holds, with the same facts, and the written state is outside the forbidden configuration (for a deletion, no record still points
at the deleted record). The state that the rule reads holds every
prohibition (`ProhibitionUse.ALL`) when the input sets the rule off directly (an act, a part of an act, a refinement of a transient act, a schedule, or
`after commit`), and holds only the prohibitions that no rule moves (`ProhibitionUse.BETWEEN_COMMITS`) otherwise.

How the written state is described, with no new kind of node in the tableau:

- An assignment `w.f = e` makes the forbidden configuration be read about `w` itself, with every read of `f` on `w` replaced by `e`.
- A creation `C from { ... }` gives two cases. The forbidden configuration holds for the new record, whose field reads are replaced by the
  expressions of the creation block (a timestamp becomes `now`, an optional field with no value becomes absent). Or the configuration holds for a record
  that exists already, and the only change is in the counts over `C`: `count(c) >= n` becomes `count(c) >= n or (the new record is in c and count(c) >= n - 1)`.
  A unique key is a count, so a key needs no special case. A collection that starts from the new record is empty, because no record can point at a record that does not exist yet.
- A delete of a record that a required reference holds asks whether a record that the rule does not delete or re-point can still hold the deleted record. The
  `is held` test is read for this command only (`Conditions(model, readHeld = true)`), so that a guard such as `never (CloseAccount where seller is held)` is a fact.
- A write that only adds records where the constraint needs fewer of them, or only removes records where the constraint needs more of them, is safe with no question.

The answers, when the first question is possible, depend on the second question:

- `error`: the second question is contradictory, so every firing of the rule leaves a refused state, and no rule that the rule sets off, directly or later, moves the constraint.
  The rule can never succeed, so the spec contradicts itself.
- `every firing rolls back unless repaired`: the second question is contradictory, and some rule in the chain moves the constraint. The report names the rule and does not follow the repair. This is not listed as an error.
- `inputs refused at transaction end`: the second question is possible, so some firing succeeds and some input is refused when the transaction ends, by the constraint. The report keeps a
  sketch as an example of such an input and names no one as wrong. When the second question is `could not tell`, the case stays here and the report says that the tableau could not tell whether some firing succeeds.
  The report then sorts the case into one of three groups, described next.

The other answers are `could not tell` (with the reason), `safe`, and `rule can never fire`. The last one is a note, not an error: the trigger of the rule alone is contradictory (the check runs for
a rule that has a safe answer), so every answer for the rule is safe for that reason. A constraint that reads the written
record through a link of another record, a selection over a collection that the rule adds to, a write inside a `for each` block, a fan-out assignment, and
several writes that one constraint reads all give `could not tell`. A sum over a collection that the rule adds to is followed (see "A sum that a rule adds to" below). A kept act that sets a rule off is assumed to meet the constraints about its own shape. The index has one
column for each answer, and the two advisory columns.

### A sum that a rule adds to

When a constraint reads `sum(c, f)` and the rule creates a record that may join the collection `c`, the sum after the write is the sum before the write, plus `f` of the new
record when the new record belongs to `c`, and plus nothing otherwise. For a filtered collection such as `fills where ConsumingFill`, the question decides membership from the
values that the creation block gives, and the tableau tries both cases when the values do not decide. The sum before the write is the value in the books that the firing reads, and
those books are settled, so the constraint holds there. The question then reads as a linear one: for `RecordFill` in the pharmacy example, `quantity <= onHand`, `onHand >= 0`, and
`onHand - quantity < 0` cannot hold together, so the answer is safe; and for `AdjustCount`, the new balance is `onHand + (counted - onHand) = counted`, which constraint 11 keeps
above zero. The same form lets the tree of consequences count several creations that join one sum in one transaction (one pass for each created record), so two rules that fire for
the same act and each add a record are both counted.

The reading stops, with a reason, when it would not be certain. A rule or consequence that writes the summed field, the link that the collection follows, or a field that the filter reads
is stopped by the test of which writes move the constraint (the same test as for a count), and so is a delete of a record of the collection. A summed field that is not stored, or that
the new record may leave absent, and a filter that reads the created shape, give `could not tell` with the reason.

The tableau does not reason exactly about a sum, so a question about a sum often ends without an example, because the closing step (see `Closing.kt`) treats the records of the branch as
the whole database, and a forbidden state may need an earlier record in the collection (an earlier fill that took stock from the lot). Before the question is given up, the tableau asks
a stronger form for each summed collection: the same question with the extra demand that one record of that collection already exists. An example of a stronger form is an example of the
question, so the answer stays sound. The mutant `ph-fill-dispensable-received` is found this way, and the witness search then finds a witness of 11 transactions (with `--witness-steps 12`).

### Which refused inputs the report shows by default

The six cases in the Velle examples (the keys in `bookings` and `pharmacy`, the fill number in `pharmacy`, and the hand-over in `moderation`) are refused at the end on purpose, and the spec comments say so,
so a plain list of them tells the author nothing new. The default report therefore lists only the inputs that the author probably did not see coming. The code is `Refusals.attend`, with helpers in `tableau/RefusalAttention.kt`.
A case counts only when the tableau showed that some firing succeeds, the rule is set off directly by an act (a transient act, or a kept act that arrives from outside), and the rule reads the settled books.
For such a case, the classification goes in this order:

1. **The refused configuration depends on the books.** After the write, the refused configuration reads something other than scalar fields of the act and literals: a key, a count, a held reference, a field of another record, or `now` and `today`.
   The door cannot decide such a refusal from the input alone. The case is shown only with `--all-inputs`.
2. **A door refusal with a gap** (listed by default). The refused configuration depends only on scalar fields of the act and on literals, and some prohibition over the act (a refusal over a transient act, or a prohibition over a kept act)
   reads at least one of the act fields that the refused configuration reads. The tableau has already used every refusal of the act as a fact, so the refused input that the tableau found passes every refusal. The author checked the value at the door,
   and the check leaves part of what the constraint refuses, as when the door refuses `amount <= 0` and the stored loan needs `amount >= 100`.
3. **A value check that the door could make** (listed by default). The same condition on the refused configuration, and no refusal of the act reads those fields. The input travels through the rules only to be refused at the end,
   and the door could have decided the answer from the input alone.

For the cases that the report lists, the report prints the refused inputs as a condition, with the condition printer: the conjunction of the trigger of the rule, the negation of each refusal of the act that reads the same fields (so, the inputs that pass the door),
and the refused configuration after the write, simplified by the negation normal form that the tableau already uses. The report keeps the sketch of one refused input as well. When every comparison that mentions a numeric act field compares the field with a number,
the report also gives the values that the field takes among the refused inputs. The code asks the tableau, for each cell of the number line that the compared numbers cut (each point, and each gap between the points), whether an input in the cell is refused at the end, and merges the cells
that are possible. For `amount` with the door refusal `amount <= 0` and the constraint `amount >= 100`, the answer is `amount > 0 and amount < 100`. A field that is compared with a sum or a product gets no range.

The `examples/` folder holds small specs that show each group, and each spec has a comment that explains the intended finding: `loan-request.velle` (a door refusal with a gap, with a range), `parts-order.velle` (a door refusal with a gap over a sum of two fields, with no range),
`studio-reservation.velle` (a value check that the door could make), and `seat-claim.velle` (a control: a unique key, which is not listed by default). The reasoner does not read a product of two fields, so a condition such as `quantity * unitPrice <= limit` gives `could not tell`
and the sum stands in for the combined condition. `RefusalExamplesTest` runs the classification on each example, and on the three Velle examples that have refused inputs.

### Checking the examples of the refusals with the evaluator

Every example that a refusal finding keeps is checked by the independent evaluator, the way `--cross-check` checks the Possible answers of the map. A finding keeps one example for the first
question (a state that the constraint refuses after the write), and, when some firing succeeds, a second example for the complement question (a state that the constraint accepts after the write).
The tableau reads the written state off the state before the write, by replacing the written fields with the expressions of the rule. The check does not trust that step. The code is `RefusalCheck.kt`,
and the write itself is applied by `ApplyWrite.kt`, which only changes the records of an example. The check takes the example as the state before the write and runs five steps. A failure names the step.

1. Every prohibition that the question used as a fact holds for every record of its shape. The facts follow the setting of the question: every prohibition when the rule reads the settled books,
   and only the prohibitions that no rule moves when the rule reads a state between commits. The refusals of the act are among the facts.
2. The trigger of the rule holds for the subject.
3. The writes of the rule are worked out in the state before the write (an assigned value, a created record with its defaults, a timestamp as `now`, an absent optional field, the record that a deletion removes) and applied.
4. In the state after the write, the forbidden configuration of the constraint holds for some record. For a deletion, some record still points at the deleted record. For the example of the complement question,
   the forbidden configuration holds for no record that it did not already hold for, and for a deletion no record points at the deleted record.
5. For a case that the report sorts by what the author expected, the example meets the input condition that the report prints.

The evaluator is three-valued. A step that the evaluator cannot decide makes the example unchecked, with the reason, and never makes the example agreed. The report says under each example either
"Checked by the evaluator" or "Not checked by the evaluator" with the reason, and prints a disagreement in full. The flags `--refusals --cross-check [spec]` run every refusal question over the Velle examples and the
examples of this project, write no report, and print for each spec how many examples there are, how many the evaluator checked, how many agreed, how many disagreed, and how many could not be checked, then every disagreement with the failing step,
and the reasons for the examples that were not checked.

The first run of the check found one problem in the witnesses. A deletion question such as `payout.seller = successor` followed by `delete departing` asks only whether `successor` and `departing` are the same record,
so the tableau answered with a state that holds no payout at all, and the rule has nothing to move in that state. The question now also holds parts that are true of every state and only make the tableau build the records that the
writes read (`Checking.reach` in `Refusals.kt`), so that each example holds the record that the rule writes. No verdict changed.

### Two advisories in the same report

The same command reports two advisories, which are not errors. Both reports leave a prohibition out of the facts on purpose, through the `excludedProhibitions`
setting of `Tableau`, so that no question is answered by the prohibition that the question is about.

**A constraint that the rules already guarantee.** The constraint P over a kept shape S holds in every settled state because of the rules alone when an
induction over the commits goes through. The start of the induction is the empty system, so S must have at least one creating rule, S must not be an act
(a kept act is submitted from outside), and S must not arrive as a part of an act's closure (`with`), which also comes from outside. A shape that no rule creates
holds records that only the prohibitions promise, so no advisory is made for such a shape. The step is the question that the report already asks, for every write
that moves P, and the step includes every creation of S, which `ProhibitionMovement.moves` counts when the base shape is given. The state before the write may meet P,
which is the induction hypothesis. The state after the write may not: the written state is described from the state before the write, and a rule that reads a state
between commits, where an earlier rule may have created a record that breaks P, does not use P at all. An answer of "could not tell" for any rule gives no advisory and a line
in the list of cases that the tableau could not decide. The proof uses every other prohibition, refusals at the door included, so a guaranteed constraint may rest on a refusal
that is itself reported below, and a reader should not remove both.

**A refusal that duplicates a constraint.** The refusal Q over a transient act A is redundant for a rule R that A sets off when A arrives and a constraint P that R
moves, when all of these hold, with Q left out of the facts: an act that breaks Q always sets off R (the forbidden configuration of Q and the negation of the trigger of R cannot
hold together); such an act always makes R write a state that P refuses (the forbidden configuration of Q, the trigger of R, and a written state outside the forbidden configuration
of P cannot hold together, and the state before the write meets every constraint); and no other rule that moves P is set off by R, by the rules that R sets off, or by the arrival of
A beside R. The check also asks that some act can break Q and set off R, so that a refusal that the other refusals already make idle is not reported as duplicating P. The advisory says that a
refusal at the door gives a clean answer instead of a rollback, so keeping the refusal can be good style. A rule that handles only some of the acts that Q turns away
(for example `RefuseCorrection` beside `ApplyCorrection` in pharmacy) means that Q is not redundant, because the other acts get a recorded refusal and no rollback.

### Writes that an `undeletable` or `frozen` refinement forbids

A refinement can declare `undeletable`, and it can declare `frozen` (a list of stored fields, or a bare `frozen` for every stored field). The Reference says that "while the record is a member, no rule may delete it", and that
"a write to a frozen field is illegal at any commit where the record was a member before the commit. The commit that makes it a member may still write." Neither gate describes a state that an act is refused into. Each gate limits what the rules may do,
so the test is strict: a rule is an error when one firing of the rule can delete a member, or can write a frozen field of a member, even when other firings of the rule are harmless. The code is the section "Writes against `undeletable` and `frozen`" in
`tableau/Refusals.kt`, with the declarations and the answer types in `tableau/WriteGates.kt`.

Every delete of a rule is asked against every `undeletable` refinement of the deleted record's shape, and every assignment is asked against every refinement that freezes the assigned field. A write counts when the rule assigns the field, whatever the value
(the Reference does not exempt a write of the value that the field holds already). A write to a record that the same rule creates is left out, because the record was not in the state before the commit. Membership is judged in the state that the firing reads,
which is the state just before the commit of the firing (evaluation.md, "Processing one commit"), so the tree of consequences is not needed. The question for the tableau is whether the trigger of the rule can hold together with membership of the written record in the refinement.
A contradiction makes the write safe. Anything else is a suspected error, and the witness rule applies as for every error: the finding is an error only when the witness search finds a sequence of transactions from empty books in which the rule fires, and the state just before one
of its commits holds the written record as a member (`WitnessTarget.forWrite`, which reads the new `writes` list of a settled run: `TransactionRun` now records each assignment and deletion of an existing record, with the state before the commit). Without a witness, the finding is "could not tell",
marked as a suspected error, with the bound that stopped the search. The findings have their own section in each refusal report and their own columns in the index, and the report lists them by default, because they are errors. The examples
`examples/listing-rejected-sweep.velle` and `examples/invoice-void-frozen.velle` are valid specs in which the trigger alone allows a forbidden write, and the rules make that state unreachable.

## The refinement map

`./gradlew run --args="--map [spec]"` builds a map of how the refinements of a spec relate to each other. With no spec,
the flag maps every spec under `../velle/examples`. The code lives in the package `conditionsolver.map`:
`RefinementMap.build` returns a `SpecMap`, and `MapReport` turns the `SpecMap` into text and Markdown.

For each base shape, the map takes the refinements whose single base is that shape, and lists a refinement that has
more than one base shape (a union across shapes) as skipped. For a refinement A, `in(A)` is the expanded
membership test, which keeps the name of A, and `out(A)` is the expanded negation of the test. The map first asks whether
`in(A)` can hold, and an A that is contradictory is reported as empty and left out of the pairs. For every other pair
{A, B}, the map asks the tableau four questions: can a record be in both, in A and not in B, in B and not in A, and
in neither. Each answer is proven impossible, shown possible by a sketch, or not settled. The answers sort the pair, in
this order, into: the same records; A is always a B (strictly when the opposite case is shown, "possibly the same" when
the opposite case is not settled), or the other way round; never overlap (a split when no record can be in neither);
partly overlap (all of both, A only, and B only are shown); or not settled, with a list of the facts that are known.

The hierarchy is built from the proven "always a" relation. Refinements that are the same records share one entry, and a
direct edge is dropped when a longer chain of edges gives the same fact (transitive reduction). The program prints a
summary and writes Markdown to `reports/map-<specname>.md`: a paragraph in plain words, the hierarchy, a table of
pairs with the tableau's explanation as evidence, a Mermaid diagram, and the empty and skipped refinements. When the flag
maps every example, the program also writes `reports/map-index.md`, which lists each spec with its counts, and prints
the time that each spec took. A comparison that involves a derived value or a sum is never exact, so a pair that depends on
such a comparison usually stays not settled.

### What blocks the pairs that are not settled

`./gradlew run --args="--inventory [spec]"` maps every example spec with every prohibition in use, asks the open questions of each
"not settled" pair again, and sorts each condition that the tableau does not reason about exactly into a category: (a) two
collections over the same records related by filtering, (b) a count or a sum that needs a witness, (c) equality between records or
texts, (d) a product, division, or remainder, (e) a comparison with `now` or `today` that cannot be read, and (f) something else,
with a note of the kind of condition. The program writes `reports/unsettled-inventory.md`, with counts per spec, the pairs that
a category alone blocks, two examples per category, and the category of every pair. The code is in `map/Inventory.kt`.

### Build note: the Money type

Several example specs (billing, for one) use the extension type `Money`, which Velle registers through a type library that is a module of
its own, `velle:finance`. Without the library on the classpath, the Model reads every `Money` field as an unknown type, and the tableau
cannot read the stored amounts. `build.gradle.kts` therefore adds `runtimeOnly("velle:finance")`. The library holds the type and no checking code.

