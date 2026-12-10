# Refusals: batches

A constraint is a `never` or a `requires` over a kept shape, and the constraint must hold in the settled state at the end of a transaction. A required reference that points at a record also holds that record in place. A rule can write a state that a constraint refuses. Velle then rolls the whole transaction back, including the act that started the transaction, and keeps no record of the refusal. A prohibition over a transient act is different: Velle checks the prohibition once, when the act arrives, so no rule can break the prohibition. For each rule and each constraint that the rule moves, the tableau asked whether the state that the rule writes can meet the forbidden configuration, starting from a state that the rule can read with the trigger of the rule holding.

## Summary

| answer | questions |
|---|---|
| error | 0 |
| may roll back | 0 |
| could not tell | 0 |
| safe | 0 |

The tableau took 1 ms.

## Errors

None.

## May roll back

None.

## Could not tell

None.

## Safe

None.

## Advisory: constraints that the rules already guarantee

None.

## Advisory: refusals that duplicate a constraint

None.

## Advisories that the tableau could not decide

None.

## Constraints that the tableau cannot read

No question was asked about these constraints.

- 3: never (PeptideBatch where (origin is Composition) and (exists (origin.components where source.peptide != this.peptide))). Left out because the condition has an unresolved part: 'Origin' has no member 'components'.
- 5: never (PeptideBatch where this in lineage). Left out because the condition has an unresolved part: 'in' with something other than a list.
