# Refinement map: batches

The map took 30 ms. Every relationship below is proven by the tableau, or shown by one of the tableau's sketches. Anything else is reported as not settled.

## PeptideBatch

PeptideBatch has 4 refinements. 3 pairs partly overlap, 3 pairs are not settled.

### Hierarchy

- Fermented
- Ordered
- Composite
- Depleted

### Pairs

| A | B | relationship | evidence |
|---|---|---|---|
| Fermented | Ordered | Fermented and Ordered partly overlap. | Shown possible, Fermented and Ordered together: a sketch of 2 records (PeptideBatch, Origin)<br>Shown possible, Fermented outside Ordered: a sketch of 2 records (PeptideBatch, Origin)<br>Shown possible, Ordered outside Fermented: a sketch of 2 records (PeptideBatch, Origin)<br>Shown possible, outside both: a sketch of 2 records (PeptideBatch, Origin) |
| Fermented | Composite | Fermented and Composite partly overlap. | Shown possible, Fermented and Composite together: a sketch of 2 records (PeptideBatch, Origin)<br>Shown possible, Fermented outside Composite: a sketch of 2 records (PeptideBatch, Origin)<br>Shown possible, Composite outside Fermented: a sketch of 2 records (PeptideBatch, Origin)<br>Shown possible, outside both: a sketch of 2 records (PeptideBatch, Origin) |
| Fermented | Depleted | Not settled: whether Fermented and Depleted can overlap is not settled; whether Fermented is always a Depleted is not settled; whether Depleted is always a Fermented is not settled; whether a record can be in neither is not settled. | Not settled, Fermented and Depleted together: no clash found, but the tableau did not reason about: this.remainingMg (= (this.quantityMg - this.consumedMg (= sum(#1 Component related to this by Component.source, amountMg)))) <= 0<br>Not settled, Fermented outside Depleted: no clash found, but the tableau did not reason about: this.remainingMg (= (this.quantityMg - this.consumedMg (= sum(#1 Component related to this by Component.source, amountMg)))) > 0<br>Not settled, Depleted outside Fermented: no clash found, but the tableau did not reason about: this.remainingMg (= (this.quantityMg - this.consumedMg (= sum(#1 Component related to this by Component.source, amountMg)))) <= 0<br>Not settled, outside both: no clash found, but the tableau did not reason about: this.remainingMg (= (this.quantityMg - this.consumedMg (= sum(#1 Component related to this by Component.source, amountMg)))) > 0 |
| Ordered | Composite | Ordered and Composite partly overlap. | Shown possible, Ordered and Composite together: a sketch of 2 records (PeptideBatch, Origin)<br>Shown possible, Ordered outside Composite: a sketch of 2 records (PeptideBatch, Origin)<br>Shown possible, Composite outside Ordered: a sketch of 2 records (PeptideBatch, Origin)<br>Shown possible, outside both: a sketch of 2 records (PeptideBatch, Origin) |
| Ordered | Depleted | Not settled: whether Ordered and Depleted can overlap is not settled; whether Ordered is always a Depleted is not settled; whether Depleted is always an Ordered is not settled; whether a record can be in neither is not settled. | Not settled, Ordered and Depleted together: no clash found, but the tableau did not reason about: this.remainingMg (= (this.quantityMg - this.consumedMg (= sum(#1 Component related to this by Component.source, amountMg)))) <= 0<br>Not settled, Ordered outside Depleted: no clash found, but the tableau did not reason about: this.remainingMg (= (this.quantityMg - this.consumedMg (= sum(#1 Component related to this by Component.source, amountMg)))) > 0<br>Not settled, Depleted outside Ordered: no clash found, but the tableau did not reason about: this.remainingMg (= (this.quantityMg - this.consumedMg (= sum(#1 Component related to this by Component.source, amountMg)))) <= 0<br>Not settled, outside both: no clash found, but the tableau did not reason about: this.remainingMg (= (this.quantityMg - this.consumedMg (= sum(#1 Component related to this by Component.source, amountMg)))) > 0 |
| Composite | Depleted | Not settled: whether Composite and Depleted can overlap is not settled; whether Composite is always a Depleted is not settled; whether Depleted is always a Composite is not settled; whether a record can be in neither is not settled. | Not settled, Composite and Depleted together: no clash found, but the tableau did not reason about: this.remainingMg (= (this.quantityMg - this.consumedMg (= sum(#1 Component related to this by Component.source, amountMg)))) <= 0<br>Not settled, Composite outside Depleted: no clash found, but the tableau did not reason about: this.remainingMg (= (this.quantityMg - this.consumedMg (= sum(#1 Component related to this by Component.source, amountMg)))) > 0<br>Not settled, Depleted outside Composite: no clash found, but the tableau did not reason about: this.remainingMg (= (this.quantityMg - this.consumedMg (= sum(#1 Component related to this by Component.source, amountMg)))) <= 0<br>Not settled, outside both: no clash found, but the tableau did not reason about: this.remainingMg (= (this.quantityMg - this.consumedMg (= sum(#1 Component related to this by Component.source, amountMg)))) > 0 |

### Diagram

```mermaid
graph TD
  Fermented["Fermented"]
  Ordered["Ordered"]
  Composite["Composite"]
  Depleted["Depleted"]
```

## Skipped refinements

These refinements do not have exactly one base shape, so the map does not compare them.

- Origin: over Composition and ExternalOrder and Fermentation.
