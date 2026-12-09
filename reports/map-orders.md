# Refinement map: orders

The map took 0 ms, with prohibitions set to all. Every relationship below is proven by the tableau, or shown by one of the tableau's sketches. Anything else is reported as not settled.

## Product

Product has 2 refinements. 1 pair partly overlaps.

### Hierarchy

- ProductInFamily
- ProductOfFamily

### Pairs

| A | B | relationship | evidence |
|---|---|---|---|
| ProductInFamily | ProductOfFamily | ProductInFamily and ProductOfFamily partly overlap. | Shown possible, ProductInFamily and ProductOfFamily together: a sketch of 1 record (Product)<br>Shown possible, ProductInFamily outside ProductOfFamily: a sketch of 1 record (Product)<br>Shown possible, ProductOfFamily outside ProductInFamily: a sketch of 1 record (Product)<br>Shown possible, outside both: a sketch of 1 record (Product) |

### Diagram

```mermaid
graph TD
  ProductInFamily["ProductInFamily"]
  ProductOfFamily["ProductOfFamily"]
```

## Skipped refinements

These refinements do not have exactly one base shape, so the map does not compare them.

- Change: over Listing and PriceChange.
