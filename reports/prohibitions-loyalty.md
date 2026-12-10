# Prohibitions: loyalty

The refinement map of the spec was built three times: with prohibitions off, with the prohibitions that read only the fields of their own record (own), and with every prohibition (all). A prohibition is a background fact about every record of its shape: the forbidden configuration does not hold for the record.

## Summary

| | off | own | all |
|---|---|---|---|
| empty refinements | 0 | 0 | 0 |
| base shapes with no record | 0 | 0 | 0 |
| prohibitions not used | 0 | 0 | 0 |
| questions | 7 | 16 | 16 |
| questions that hit the node limit | 0 | 0 | 0 |
| questions the tableau could not tell | 0 | 0 | 0 |
| time in ms | 1 | 2 | 0 |

Of the pairs that change, 0 gain a proof and 1 lose certainty: a pair "loses certainty" when a prohibition adds a fact that the tableau does not reason about exactly, so that an answer that was shown possible is now only "no clash found".

Pairs that change classification: 1 pair between off and own, 0 pairs between own and all, 1 pair between off and all.

## Empty refinements and base shapes

No refinement or base shape is empty under any setting.

## Pairs whose classification changes

| base | A | B | off | own | all | effect | prohibitions | what changed |
|---|---|---|---|---|---|---|---|---|
| Purchase | QualifiedPurchase | VipPurchase | partly overlap | not settled | not settled | certainty lost |  | own: QualifiedPurchase and VipPurchase together, now not settled: no clash found, but the tableau did not reason about: not this.member.referrer == this.member<br>own: QualifiedPurchase outside VipPurchase, now not settled: no clash found, but the tableau did not reason about: not this.member.referrer == this.member<br>own: VipPurchase outside QualifiedPurchase, now not settled: no clash found, but the tableau did not reason about: not this.member.referrer == this.member<br>own: outside both, now not settled: no clash found, but the tableau did not reason about: not this.member.referrer == this.member |

## Prohibitions not used

Every prohibition is used under own and all.

## Prohibitions of the spec

- 1: never (Member where referrer == this)
- 2: never (Purchase where amount <= 0)
