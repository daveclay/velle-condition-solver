# Prohibitions: gallery

The refinement map of the spec was built three times: with prohibitions off, with the prohibitions that read only the fields of their own record (own), and with every prohibition (all). A prohibition is a background fact about every record of its shape: the forbidden configuration does not hold for the record.

## Summary

| | off | own | all |
|---|---|---|---|
| empty refinements | 0 | 0 | 0 |
| base shapes with no record | 0 | 0 | 0 |
| prohibitions not used | 0 | 2 | 1 |
| questions | 8 | 15 | 15 |
| questions that hit the node limit | 0 | 0 | 0 |
| questions the tableau could not tell | 0 | 0 | 0 |
| time in ms | 0 | 0 | 0 |

Of the pairs that change, 0 gain a proof and 1 lose certainty: a pair "loses certainty" when a prohibition adds a fact that the tableau does not reason about exactly, so that an answer that was shown possible is now only "no clash found".

Pairs that change classification: 0 pairs between off and own, 1 pair between own and all, 1 pair between off and all.

## Empty refinements and base shapes

No refinement or base shape is empty under any setting.

## Pairs whose classification changes

| base | A | B | off | own | all | effect | prohibitions | what changed |
|---|---|---|---|---|---|---|---|---|
| Comment | PostComment | PhotoComment | partly overlap | partly overlap | not settled | certainty lost |  | all: PostComment and PhotoComment together, now not settled: no clash found, but the tableau did not reason about: this.target.author != this.author<br>all: PostComment outside PhotoComment, now not settled: no clash found, but the tableau did not reason about: this.target.author != this.author |

## Prohibitions not used

Under all, the tableau cannot read:

- 1: never (Content where (creditLine is some) and (source is none)). Left out because the prohibition has no single base shape.

Under own, the tableau also leaves out the prohibitions that read beyond their own record:

- 2: never (Comment where (target is Post) and (target.author == author)). Left out because the condition reads this.target, which is another record, to test whether the record is a Post.

## Prohibitions of the spec

- 1: never (Content where (creditLine is some) and (source is none))
- 2: never (Comment where (target is Post) and (target.author == author))
