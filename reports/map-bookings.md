# Refinement map: bookings

The map took 4 ms, with prohibitions set to all. Every relationship below is proven by the tableau, or shown by one of the tableau's sketches. Anything else is reported as not settled.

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
| Unserved | Untold | Untold is always an Unserved, and strictly so: some Unserved is not an Untold. | Shown possible, Unserved and Untold together: a sketch of 1 record (Waitlist)<br>Shown possible, Unserved outside Untold: a sketch of 2 records (Waitlist, Notice)<br>Proven impossible, Untold outside Unserved: this must be an Unserved (from part 1, through the definition of Untold), and must not be one (from part 2).<br>Not settled, outside both: no clash found, but the tableau did not reason about: a Booking == a Booking |

### Diagram

```mermaid
graph TD
  Unserved["Unserved"]
  Untold["Untold"]
  Untold --> Unserved
```
