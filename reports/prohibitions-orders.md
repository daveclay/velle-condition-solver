# Prohibitions: orders

The refinement map of the spec was built three times: with prohibitions off, with the prohibitions that read only the fields of their own record (own), and with every prohibition (all). A prohibition is a background fact about every record of its shape: the forbidden configuration does not hold for the record.

## Summary

| | off | own | all |
|---|---|---|---|
| empty refinements | 0 | 0 | 0 |
| base shapes with no record | 0 | 0 | 0 |
| prohibitions not used | 0 | 2 | 0 |
| questions | 6 | 23 | 23 |
| questions that hit the node limit | 0 | 0 | 0 |
| questions the tableau could not tell | 0 | 0 | 0 |
| time in ms | 0 | 1 | 0 |

Of the pairs that change, 0 gain a proof and 0 lose certainty: a pair "loses certainty" when a prohibition adds a fact that the tableau does not reason about exactly, so that an answer that was shown possible is now only "no clash found".

Pairs that change classification: 0 pairs between off and own, 0 pairs between own and all, 0 pairs between off and all.

## Empty refinements and base shapes

No refinement or base shape is empty under any setting.

## Pairs whose classification changes

No pair changes classification.

## Prohibitions not used

Under all, the tableau cannot read:

- nothing.

Under own, the tableau also leaves out the prohibitions that read beyond their own record:

- 3: never (PriceRequest where count(requestedItems) == 0). Left out because the condition reads a collection of RequestedItem records.
- 4: never (CatalogueUpdate where count(changes) == 0). Left out because the condition reads a collection of Change records.

## Prohibitions of the spec

- 1: never (Order where length(cardNumber) < 12)
- 2: never (OrderLine where quantity <= 0)
- 3: never (PriceRequest where count(requestedItems) == 0)
- 4: never (CatalogueUpdate where count(changes) == 0)
