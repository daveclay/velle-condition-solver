# Refinement map: batches

The map took 118 ms, with prohibitions set to all. Every relationship below is proven by the tableau, or shown by one of the tableau's sketches. Anything else is reported as not settled.

Closing: 26 questions tried to close collections, 26 ended in a checked example, 0 did not, 7 members were added, 0 stopped at a cap, 104 ms.

## PeptideBatch

PeptideBatch has 4 refinements. 3 pairs never overlap without covering every record, 3 pairs partly overlap.

### Hierarchy

- Fermented
- Ordered
- Composite
- Depleted

### Pairs

| A | B | relationship | evidence |
|---|---|---|---|
| Fermented | Ordered | Fermented and Ordered never overlap. | Proven impossible, Fermented and Ordered together: this.origin must be an ExternalOrder (from part 2, through the definition of Ordered), and must be a Fermentation (from part 1, through the definition of Fermented), but a record of Origin has exactly one of the shapes.<br>Shown possible, Fermented outside Ordered: a checked example of 2 records (PeptideBatch, Origin)<br>Shown possible, Ordered outside Fermented: a checked example of 2 records (PeptideBatch, Origin)<br>Shown possible, outside both: a checked example of 2 records (PeptideBatch, Origin)<br>Example, Fermented outside Ordered: #0 PeptideBatch (this): quantityMg=1, origin=#1; #1 Fermentation (this.origin) |
| Fermented | Composite | Fermented and Composite never overlap. | Proven impossible, Fermented and Composite together: this.origin must be a Composition (from part 2, through the definition of Composite), and must be a Fermentation (from part 1, through the definition of Fermented), but a record of Origin has exactly one of the shapes.<br>Shown possible, Fermented outside Composite: a checked example of 2 records (PeptideBatch, Origin)<br>Shown possible, Composite outside Fermented: a checked example of 2 records (PeptideBatch, Origin)<br>Shown possible, outside both: a checked example of 2 records (PeptideBatch, Origin)<br>Example, Fermented outside Composite: #0 PeptideBatch (this): quantityMg=1, origin=#1; #1 Fermentation (this.origin) |
| Fermented | Depleted | Fermented and Depleted partly overlap. | Shown possible, Fermented and Depleted together: a checked example of 3 records (PeptideBatch, Origin, Component)<br>Shown possible, Fermented outside Depleted: a checked example of 2 records (PeptideBatch, Origin)<br>Shown possible, Depleted outside Fermented: a checked example of 3 records (PeptideBatch, Origin, Component)<br>Shown possible, outside both: a checked example of 2 records (PeptideBatch, Origin)<br>Example, Fermented and Depleted together: #0 PeptideBatch (this): quantityMg=1, origin=#1; #1 Fermentation (this.origin); #2 Component (a Component of this): amountMg=1, source=#0 |
| Ordered | Composite | Ordered and Composite never overlap. | Proven impossible, Ordered and Composite together: this.origin must be a Composition (from part 2, through the definition of Composite), and must be an ExternalOrder (from part 1, through the definition of Ordered), but a record of Origin has exactly one of the shapes.<br>Shown possible, Ordered outside Composite: a checked example of 2 records (PeptideBatch, Origin)<br>Shown possible, Composite outside Ordered: a checked example of 2 records (PeptideBatch, Origin)<br>Shown possible, outside both: a checked example of 2 records (PeptideBatch, Origin)<br>Example, Ordered outside Composite: #0 PeptideBatch (this): quantityMg=1, origin=#1; #1 ExternalOrder (this.origin): orderItem="text 1" |
| Ordered | Depleted | Ordered and Depleted partly overlap. | Shown possible, Ordered and Depleted together: a checked example of 3 records (PeptideBatch, Origin, Component)<br>Shown possible, Ordered outside Depleted: a checked example of 2 records (PeptideBatch, Origin)<br>Shown possible, Depleted outside Ordered: a checked example of 3 records (PeptideBatch, Origin, Component)<br>Shown possible, outside both: a checked example of 2 records (PeptideBatch, Origin)<br>Example, Ordered and Depleted together: #0 PeptideBatch (this): quantityMg=1, origin=#1; #1 ExternalOrder (this.origin): orderItem="text 1"; #2 Component (a Component of this): amountMg=1, source=#0 |
| Composite | Depleted | Composite and Depleted partly overlap. | Shown possible, Composite and Depleted together: a checked example of 3 records (PeptideBatch, Origin, Component)<br>Shown possible, Composite outside Depleted: a checked example of 2 records (PeptideBatch, Origin)<br>Shown possible, Depleted outside Composite: a checked example of 3 records (PeptideBatch, Origin, Component)<br>Shown possible, outside both: a checked example of 2 records (PeptideBatch, Origin)<br>Example, Composite and Depleted together: #0 PeptideBatch (this): quantityMg=1, origin=#1; #1 Composition (this.origin): mixedOn=2024-10-04; #2 Component (a Component of this): amountMg=1, source=#0 |

### Diagram

```mermaid
graph TD
  Fermented["Fermented"]
  Ordered["Ordered"]
  Composite["Composite"]
  Depleted["Depleted"]
  Fermented -. never overlap .- Ordered
  Composite -. never overlap .- Fermented
  Composite -. never overlap .- Ordered
```

## Skipped refinements

These refinements do not have exactly one base shape, so the map does not compare them.

- Origin: over Composition and ExternalOrder and Fermentation.
