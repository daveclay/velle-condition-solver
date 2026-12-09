# Refinement map: loyalty

The map took 2 ms, with prohibitions set to all. Every relationship below is proven by the tableau, or shown by one of the tableau's sketches. Anything else is reported as not settled.

## Purchase

Purchase has 2 refinements. 1 pair is not settled.

### Hierarchy

- QualifiedPurchase
- VipPurchase

### Pairs

| A | B | relationship | evidence |
|---|---|---|---|
| QualifiedPurchase | VipPurchase | Not settled: whether QualifiedPurchase and VipPurchase can overlap is not settled; whether QualifiedPurchase is always a VipPurchase is not settled; whether VipPurchase is always a QualifiedPurchase is not settled; whether a record can be in neither is not settled. | Not settled, QualifiedPurchase and VipPurchase together: no clash found, but the tableau did not reason about: not this.member.referrer == this.member<br>Not settled, QualifiedPurchase outside VipPurchase: no clash found, but the tableau did not reason about: not this.member.referrer == this.member<br>Not settled, VipPurchase outside QualifiedPurchase: no clash found, but the tableau did not reason about: not this.member.referrer == this.member<br>Not settled, outside both: no clash found, but the tableau did not reason about: not this.member.referrer == this.member |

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
