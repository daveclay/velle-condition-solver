# Refinement map: partition_drift

The map took 1 ms, with prohibitions set to all. Every relationship below is proven by the tableau, or shown by one of the tableau's sketches. Anything else is reported as not settled.

## Note

Note has 1 refinement. There are no pairs to compare.

### Hierarchy

- LockedNote

### Pairs

There are no pairs to compare.

### Diagram

```mermaid
graph TD
  LockedNote["LockedNote"]
```

## BareEdit

BareEdit has 2 refinements. 1 pair splits the BareEdit records between them.

### Hierarchy

- ApplicableBareEdit
- RefusedBareEdit

### Pairs

| A | B | relationship | evidence |
|---|---|---|---|
| ApplicableBareEdit | RefusedBareEdit | ApplicableBareEdit and RefusedBareEdit split the records between them: every record is in exactly one of the two. | Proven impossible, ApplicableBareEdit and RefusedBareEdit together: this.note must be a LockedNote (from part 2, through the definition of RefusedBareEdit), and must not be one (from part 1, through the definition of ApplicableBareEdit).<br>Shown possible, ApplicableBareEdit outside RefusedBareEdit: a sketch of 2 records (BareEdit, Note)<br>Shown possible, RefusedBareEdit outside ApplicableBareEdit: a sketch of 2 records (BareEdit, Note)<br>Proven impossible, outside both: this.note must be a LockedNote (from part 1, through the negation of the definition of ApplicableBareEdit), and must not be one (from part 2, through the negation of the definition of RefusedBareEdit). |

### Diagram

```mermaid
graph TD
  ApplicableBareEdit["ApplicableBareEdit"]
  RefusedBareEdit["RefusedBareEdit"]
  ApplicableBareEdit -. split .- RefusedBareEdit
```

## SafeEdit

SafeEdit has 3 refinements. 1 pair never overlaps without covering every record, 2 refinements are always cases of another.

### Hierarchy

- UnhandledSafeEdit
  - ApplicableSafeEdit
  - RefusedSafeEdit

### Pairs

| A | B | relationship | evidence |
|---|---|---|---|
| UnhandledSafeEdit | ApplicableSafeEdit | ApplicableSafeEdit is always an UnhandledSafeEdit, and strictly so: some UnhandledSafeEdit is not an ApplicableSafeEdit. | Shown possible, UnhandledSafeEdit and ApplicableSafeEdit together: a sketch of 2 records (SafeEdit, Note)<br>Shown possible, UnhandledSafeEdit outside ApplicableSafeEdit: a sketch of 2 records (SafeEdit, Note)<br>Proven impossible, ApplicableSafeEdit outside UnhandledSafeEdit: this must be an UnhandledSafeEdit (from part 1, through the definition of ApplicableSafeEdit), and must not be one (from part 2).<br>Shown possible, outside both: a sketch of 2 records (SafeEdit, EditApplication) |
| UnhandledSafeEdit | RefusedSafeEdit | RefusedSafeEdit is always an UnhandledSafeEdit, and strictly so: some UnhandledSafeEdit is not a RefusedSafeEdit. | Shown possible, UnhandledSafeEdit and RefusedSafeEdit together: a sketch of 2 records (SafeEdit, Note)<br>Shown possible, UnhandledSafeEdit outside RefusedSafeEdit: a sketch of 2 records (SafeEdit, Note)<br>Proven impossible, RefusedSafeEdit outside UnhandledSafeEdit: this must be an UnhandledSafeEdit (from part 1, through the definition of RefusedSafeEdit), and must not be one (from part 2).<br>Shown possible, outside both: a sketch of 2 records (SafeEdit, EditApplication) |
| ApplicableSafeEdit | RefusedSafeEdit | ApplicableSafeEdit and RefusedSafeEdit never overlap. | Proven impossible, ApplicableSafeEdit and RefusedSafeEdit together: this.note must be a LockedNote (from part 2, through the definition of RefusedSafeEdit), and must not be one (from part 1, through the definition of ApplicableSafeEdit).<br>Shown possible, ApplicableSafeEdit outside RefusedSafeEdit: a sketch of 2 records (SafeEdit, Note)<br>Shown possible, RefusedSafeEdit outside ApplicableSafeEdit: a sketch of 2 records (SafeEdit, Note)<br>Shown possible, outside both: a sketch of 2 records (SafeEdit, EditApplication) |

### Diagram

```mermaid
graph TD
  UnhandledSafeEdit["UnhandledSafeEdit"]
  ApplicableSafeEdit["ApplicableSafeEdit"]
  RefusedSafeEdit["RefusedSafeEdit"]
  ApplicableSafeEdit --> UnhandledSafeEdit
  RefusedSafeEdit --> UnhandledSafeEdit
  ApplicableSafeEdit -. never overlap .- RefusedSafeEdit
```

## TransientEdit

TransientEdit has 2 refinements. 1 pair splits the TransientEdit records between them.

### Hierarchy

- ApplicableTransientEdit
- RefusedTransientEdit

### Pairs

| A | B | relationship | evidence |
|---|---|---|---|
| ApplicableTransientEdit | RefusedTransientEdit | ApplicableTransientEdit and RefusedTransientEdit split the records between them: every record is in exactly one of the two. | Proven impossible, ApplicableTransientEdit and RefusedTransientEdit together: this.note must be a LockedNote (from part 2, through the definition of RefusedTransientEdit), and must not be one (from part 1, through the definition of ApplicableTransientEdit).<br>Shown possible, ApplicableTransientEdit outside RefusedTransientEdit: a sketch of 2 records (TransientEdit, Note)<br>Shown possible, RefusedTransientEdit outside ApplicableTransientEdit: a sketch of 2 records (TransientEdit, Note)<br>Proven impossible, outside both: this.note must be a LockedNote (from part 1, through the negation of the definition of ApplicableTransientEdit), and must not be one (from part 2, through the negation of the definition of RefusedTransientEdit). |

### Diagram

```mermaid
graph TD
  ApplicableTransientEdit["ApplicableTransientEdit"]
  RefusedTransientEdit["RefusedTransientEdit"]
  ApplicableTransientEdit -. split .- RefusedTransientEdit
```
