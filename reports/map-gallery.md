# Refinement map: gallery

The map took 0 ms. Every relationship below is proven by the tableau, or shown by one of the tableau's sketches. Anything else is reported as not settled.

## Comment

Comment has 2 refinements. 1 pair partly overlaps.

### Hierarchy

- PostComment
- PhotoComment

### Pairs

| A | B | relationship | evidence |
|---|---|---|---|
| PostComment | PhotoComment | PostComment and PhotoComment partly overlap. | Shown possible, PostComment and PhotoComment together: a sketch of 2 records (Comment, Content)<br>Shown possible, PostComment outside PhotoComment: a sketch of 2 records (Comment, Content)<br>Shown possible, PhotoComment outside PostComment: a sketch of 2 records (Comment, Content)<br>Shown possible, outside both: a sketch of 2 records (Comment, Content) |

### Diagram

```mermaid
graph TD
  PostComment["PostComment"]
  PhotoComment["PhotoComment"]
```

## Post

Post has 1 refinement. There are no pairs to compare.

### Hierarchy

- LongPost

### Pairs

There are no pairs to compare.

### Diagram

```mermaid
graph TD
  LongPost["LongPost"]
```

## Photo

Photo has 1 refinement. There are no pairs to compare.

### Hierarchy

- Captioned

### Pairs

There are no pairs to compare.

### Diagram

```mermaid
graph TD
  Captioned["Captioned"]
```

## Skipped refinements

These refinements do not have exactly one base shape, so the map does not compare them.

- Contribution: over Photo and Post.
- Content: over Photo and Post.
- Popular: over Photo and Post.
- Notable: over Photo and Post.
