# Refinement map: bookings

The map took 6 ms, with prohibitions set to all. Every relationship below is proven by the tableau, or shown by one of the tableau's sketches. Anything else is reported as not settled.

Closing: 2 questions tried to close collections, 2 ended in a checked example, 0 did not, 0 members were added, 0 stopped at a cap, 4 ms.

## Booking

Booking has 1 refinement. There are no pairs to compare.

### Hierarchy

- StandingBooking

### Pairs

There are no pairs to compare.

### Diagram

```mermaid
graph TD
  StandingBooking["StandingBooking"]
```

## Waitlist

Waitlist has 2 refinements. 1 refinement is always a case of another.

### Hierarchy

- Unserved
  - Untold

### Pairs

| A | B | relationship | evidence |
|---|---|---|---|
| Unserved | Untold | Untold is always an Unserved, and strictly so: some Unserved is not an Untold. | Shown possible, Unserved and Untold together: a checked example of 1 record (Waitlist)<br>Shown possible, Unserved outside Untold: a checked example of 2 records (Waitlist, Notice)<br>Proven impossible, Untold outside Unserved: this must be an Unserved (from part 1, through the definition of Untold), and must not be one (from part 2).<br>Shown possible, outside both: a checked example of 2 records (Waitlist, Booking)<br>Example, Unserved and Untold together: #0 Waitlist (this): slot=2024-10-04T00:00, name="text 1" |

### Diagram

```mermaid
graph TD
  Unserved["Unserved"]
  Untold["Untold"]
  Untold --> Unserved
```
