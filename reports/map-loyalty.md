# Refinement map: loyalty

The map took 7 ms, with prohibitions set to all. Every relationship below is proven by the tableau, or shown by one of the tableau's sketches. Anything else is reported as not settled.

## Purchase

Purchase has 2 refinements. 1 pair partly overlaps.

### Hierarchy

- QualifiedPurchase
- VipPurchase

### Pairs

| A | B | relationship | evidence |
|---|---|---|---|
| QualifiedPurchase | VipPurchase | QualifiedPurchase and VipPurchase partly overlap. | Shown possible, QualifiedPurchase and VipPurchase together: a checked example of 2 records (Purchase, Member)<br>Shown possible, QualifiedPurchase outside VipPurchase: a checked example of 2 records (Purchase, Member)<br>Shown possible, VipPurchase outside QualifiedPurchase: a checked example of 2 records (Purchase, Member)<br>Shown possible, outside both: a checked example of 2 records (Purchase, Member)<br>Example, QualifiedPurchase and VipPurchase together: #0 Purchase (this): amount=100, member=#1; #1 Member (this.member): name="text 1", tier="gold", referrer=none |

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
