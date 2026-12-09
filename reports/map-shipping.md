# Refinement map: shipping

The map took 0 ms. Every relationship below is proven by the tableau, or shown by one of the tableau's sketches. Anything else is reported as not settled.

## Order

Order has 2 refinements. 1 pair partly overlaps.

### Hierarchy

- CancelledOrder
- ShippedOrder

### Pairs

| A | B | relationship | evidence |
|---|---|---|---|
| CancelledOrder | ShippedOrder | CancelledOrder and ShippedOrder partly overlap. | Shown possible, CancelledOrder and ShippedOrder together: a sketch of 3 records (Order, Cancellation, Shipment)<br>Shown possible, CancelledOrder outside ShippedOrder: a sketch of 2 records (Order, Cancellation)<br>Shown possible, ShippedOrder outside CancelledOrder: a sketch of 2 records (Order, Shipment)<br>Shown possible, outside both: a sketch of 1 record (Order) |

### Diagram

```mermaid
graph TD
  CancelledOrder["CancelledOrder"]
  ShippedOrder["ShippedOrder"]
```
