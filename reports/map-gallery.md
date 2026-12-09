# Refinement map: gallery

The map took 1 ms, with prohibitions set to all. Every relationship below is proven by the tableau, or shown by one of the tableau's sketches. Anything else is reported as not settled.

## Comment

Comment has 2 refinements. 1 pair is not settled.

### Hierarchy

- PostComment
- PhotoComment

### Pairs

| A | B | relationship | evidence |
|---|---|---|---|
| PostComment | PhotoComment | Not settled: whether PostComment and PhotoComment can overlap is not settled; whether PostComment is always a PhotoComment is not settled; PhotoComment can be outside PostComment, as shown; a record can be in neither, as shown. | Not settled, PostComment and PhotoComment together: no clash found, but the tableau did not reason about: this.target.author != this.author<br>Not settled, PostComment outside PhotoComment: no clash found, but the tableau did not reason about: this.target.author != this.author<br>Shown possible, PhotoComment outside PostComment: a sketch of 2 records (Comment, Content)<br>Shown possible, outside both: a sketch of 2 records (Comment, Content) |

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
