# Refinement map: gallery

The map took 2 ms, with prohibitions set to all. Every relationship below is proven by the tableau, or shown by one of the tableau's sketches. Anything else is reported as not settled.

Closing: 2 questions tried to close collections, 2 ended in a checked example, 0 did not, 0 members were added, 0 stopped at a cap, 0 ms.

## Comment

Comment has 2 refinements. 1 pair splits the Comment records between them.

### Hierarchy

- PostComment
- PhotoComment

### Pairs

| A | B | relationship | evidence |
|---|---|---|---|
| PostComment | PhotoComment | PostComment and PhotoComment split the records between them: every record is in exactly one of the two. | Proven impossible, PostComment and PhotoComment together: this.target must be a Photo (from part 2, through the definition of PhotoComment), and must be a Post (from part 1, through the definition of PostComment), but a record of Content has exactly one of the shapes.<br>Shown possible, PostComment outside PhotoComment: a checked example of 4 records (Comment, Content, Member, Member)<br>Shown possible, PhotoComment outside PostComment: a checked example of 2 records (Comment, Content)<br>Proven impossible, outside both: this.target must be none of the shapes Post, Photo (from part 2, through the negation of the definition of PhotoComment), but a record of Content has one of them.<br>Example, PostComment outside PhotoComment: #0 Comment (this): body="text 1", target=#1, author=#3; #1 Post (this.target): creditLine="text 2", body="text 3", author=#2, source=none; #2 Member (this.target.author): name="text 4"; #3 Member (this.author): name="text 5" |

### Diagram

```mermaid
graph TD
  PostComment["PostComment"]
  PhotoComment["PhotoComment"]
  PhotoComment -. split .- PostComment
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
