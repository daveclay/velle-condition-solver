# Prohibitions: shipping

The refinement map of the spec was built three times: with prohibitions off, with the prohibitions that read only the fields of their own record (own), and with every prohibition (all). A prohibition is a background fact about every record of its shape: the forbidden configuration does not hold for the record.

## Summary

| | off | own | all |
|---|---|---|---|
| empty refinements | 0 | 0 | 0 |
| base shapes with no record | 0 | 0 | 0 |
| prohibitions not used | 0 | 1 | 0 |
| questions | 6 | 9 | 9 |
| questions that hit the node limit | 0 | 0 | 0 |
| questions the tableau could not tell | 0 | 0 | 0 |
| time in ms | 0 | 0 | 0 |

Of the pairs that change, 1 gain a proof and 0 lose certainty: a pair "loses certainty" when a prohibition adds a fact that the tableau does not reason about exactly, so that an answer that was shown possible is now only "no clash found".

Pairs that change classification: 0 pairs between off and own, 1 pair between own and all, 1 pair between off and all.

## Empty refinements and base shapes

No refinement or base shape is empty under any setting.

## Pairs whose classification changes

| base | A | B | off | own | all | effect | prohibitions | what changed |
|---|---|---|---|---|---|---|---|---|
| Order | CancelledOrder | ShippedOrder | partly overlap | partly overlap | never overlap | proof gained | 1 | all: CancelledOrder and ShippedOrder together, now proven impossible: this must be a CancelledOrder (from part 1), and must not be one (from the prohibition 1: never (Shipment where order is CancelledOrder)). |

## Prohibitions not used

Under all, the tableau cannot read:

- nothing.

Under own, the tableau also leaves out the prohibitions that read beyond their own record:

- 1: never (Shipment where order is CancelledOrder). Left out because the condition reads this.order, which is another record, to test whether the record is a CancelledOrder.

## Prohibitions of the spec

- 1: never (Shipment where order is CancelledOrder)
