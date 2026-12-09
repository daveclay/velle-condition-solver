# Refinement map: loyalty

The map took 0 ms. Every relationship below is proven by the tableau, or shown by one of the tableau's sketches. Anything else is reported as not settled.

## Purchase

Purchase has 2 refinements. 1 pair partly overlaps.

### Hierarchy

- QualifiedPurchase
- VipPurchase

### Pairs

| A | B | relationship | evidence |
|---|---|---|---|
| QualifiedPurchase | VipPurchase | QualifiedPurchase and VipPurchase partly overlap. | Shown possible, QualifiedPurchase and VipPurchase together: a sketch of 2 records (Purchase, Member)<br>Shown possible, QualifiedPurchase outside VipPurchase: a sketch of 2 records (Purchase, Member)<br>Shown possible, VipPurchase outside QualifiedPurchase: a sketch of 2 records (Purchase, Member)<br>Shown possible, outside both: a sketch of 2 records (Purchase, Member) |

### Diagram

```mermaid
graph TD
  QualifiedPurchase["QualifiedPurchase"]
  VipPurchase["VipPurchase"]
```

## Member

Member has 1 refinement. There are no pairs to compare.

### Hierarchy

- CertifiedMember

### Pairs

There are no pairs to compare.

### Diagram

```mermaid
graph TD
  CertifiedMember["CertifiedMember"]
```
