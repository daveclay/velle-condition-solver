# Prohibitions: vendors

The refinement map of the spec was built three times: with prohibitions off, with the prohibitions that read only the fields of their own record (own), and with every prohibition (all). A prohibition is a background fact about every record of its shape: the forbidden configuration does not hold for the record.

## Summary

| | off | own | all |
|---|---|---|---|
| empty refinements | 0 | 0 | 0 |
| base shapes with no record | 0 | 0 | 0 |
| prohibitions not used | 0 | 6 | 0 |
| questions | 2 | 10 | 10 |
| questions that hit the node limit | 0 | 0 | 0 |
| questions the tableau could not tell | 0 | 0 | 0 |
| time in ms | 0 | 0 | 0 |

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

- 1: ChangePrice requires exists (VendorAssignment where (staff == this.actor) and (vendor == this.product.vendor)). Left out because the condition reads a collection of VendorAssignment records.
- 2: never (ChangePrice where price < product.cost). Left out because the condition reads this.product.cost, a field of another record.
- 3: AssignVendor requires actor to be Administrator. Left out because the condition reads this.actor, which is another record, to test whether the record is an Administrator.
- 4: ListProduct requires actor to be Administrator. Left out because the condition reads this.actor, which is another record, to test whether the record is an Administrator.
- 5: email: text unique. Left out because the condition reads a collection of Staff records.
- 6: identityId: text unique. Left out because the condition reads a collection of Staff records.

## Prohibitions of the spec

- 1: ChangePrice requires exists (VendorAssignment where (staff == this.actor) and (vendor == this.product.vendor))
- 2: never (ChangePrice where price < product.cost)
- 3: AssignVendor requires actor to be Administrator
- 4: ListProduct requires actor to be Administrator
- 5: email: text unique
- 6: identityId: text unique
