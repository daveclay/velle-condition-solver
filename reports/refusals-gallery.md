# Refusals: gallery

A constraint is a `never` or a `requires` over a kept shape, and the constraint must hold in the settled state at the end of a transaction. A required reference that points at a record also holds that record in place. A rule can write a state that a constraint refuses. Velle then rolls the whole transaction back, including the act that started the transaction, and keeps no record of the refusal. A prohibition over a transient act is different: Velle checks the prohibition once, when the act arrives, so no rule can break the prohibition. For each rule and each constraint that the rule moves, the tableau asked whether the state that the rule writes can meet the forbidden configuration, starting from a state that the rule can read with the trigger of the rule holding.

## Summary

| answer | questions |
|---|---|
| error | 0 |
| may roll back | 0 |
| could not tell | 1 |
| safe | 0 |

The tableau took 2 ms.

## Errors

None.

## May roll back

None.

## Could not tell

For each rule below, the tableau could not decide, and the reason says what stopped the tableau.

- **NotePopularity**, through the body of the rule, against (every constraint).
  The rule has no single base shape, so the tableau cannot tell what the rule writes.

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

- 1: never (Content where (creditLine is some) and (source is none)). Left out because the prohibition has no single base shape.
