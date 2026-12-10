# Prohibitions: batches

The refinement map of the spec was built three times: with prohibitions off, with the prohibitions that read only the fields of their own record (own), and with every prohibition (all). A prohibition is a background fact about every record of its shape: the forbidden configuration does not hold for the record.

## Summary

| | off | own | all |
|---|---|---|---|
| empty refinements | 0 | 0 | 0 |
| base shapes with no record | 0 | 0 | 0 |
| prohibitions not used | 0 | 4 | 2 |
| questions | 28 | 38 | 38 |
| questions that hit the node limit | 0 | 0 | 0 |
| questions the tableau could not tell | 0 | 0 | 0 |
| time in ms | 75 | 52 | 41 |

Of the pairs that change, 0 gain a proof and 0 lose certainty: a pair "loses certainty" when a prohibition adds a fact that the tableau does not reason about exactly, so that an answer that was shown possible is now only "no clash found".

Pairs that change classification: 0 pairs between off and own, 0 pairs between own and all, 0 pairs between off and all.

## Empty refinements and base shapes

No refinement or base shape is empty under any setting.

## Pairs whose classification changes

No pair changes classification.

## Prohibitions not used

Under all, the tableau cannot read:

- 3: never (PeptideBatch where (origin is Composition) and (exists (origin.components where source.peptide != this.peptide))). Left out because the condition has an unresolved part: 'Origin' has no member 'components'.
- 5: never (PeptideBatch where this in lineage). Left out because the condition has an unresolved part: 'in' with something other than a list.

Under own, the tableau also leaves out the prohibitions that read beyond their own record:

- 4: never (PeptideBatch where remainingMg < 0). Left out because the condition sums a collection of Component records.
- 6: origin: one Origin unique. Left out because the condition reads a collection of PeptideBatch records.

## Prohibitions of the spec

- 1: never (Component where amountMg <= 0)
- 2: never (PeptideBatch where quantityMg <= 0)
- 3: never (PeptideBatch where (origin is Composition) and (exists (origin.components where source.peptide != this.peptide)))
- 4: never (PeptideBatch where remainingMg < 0)
- 5: never (PeptideBatch where this in lineage)
- 6: origin: one Origin unique
