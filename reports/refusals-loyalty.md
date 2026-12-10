# Refusals: loyalty

A constraint is a `never` or a `requires` over a kept shape, and the constraint must hold in the settled state at the end of a transaction. A required reference that points at a record also holds that record in place. A rule can write a state that a constraint refuses. Velle then rolls the whole transaction back, including the act that started the transaction, and keeps no record of the refusal. A prohibition over a transient act is different: Velle checks the prohibition once, when the act arrives, so no rule can break the prohibition. For each rule and each constraint that the rule moves, the tableau asked whether the state that the rule writes can meet the forbidden configuration, starting from a state that the rule can read with the trigger of the rule holding.

## Summary

| answer | questions |
|---|---|
| error | 0 |
| may roll back | 0 |
| could not tell | 0 |
| safe | 1 |

The tableau took 0 ms.

## Errors

None.

## May roll back

None.

## Could not tell

None.

## Safe

For each pair below, the tableau showed that the written state never meets the forbidden configuration, given the state that the rule reads.

| rule | constraint | write | state read |
|---|---|---|---|
| AdmitMember | 1: never (Member where referrer == this) | the creation of a Member record from { name: name, referrer: referrer } | all |

## Advisory: constraints that the rules already guarantee

Each constraint below holds in every settled state because of the rules alone. Every rule that creates a record of the constrained shape gives the new record values outside the forbidden configuration, and every other write that can move the constraint keeps the record outside the forbidden configuration. The proof never used the constraint itself as a fact about the state after a write. A redundant constraint is not an error. The constraint still keeps the promise if a later change to the rules breaks the guarantee, and the constraint tells a reader of the spec what the author intends. The proof may rest on a refusal at the door, as on every other prohibition that holds before the write, so a constraint and the refusal that the constraint rests on should not both be removed.

- **1: never (Member where referrer == this)**
  Records are created by AdmitMember.
  - AdmitMember, through the creation of a Member record from { name: name, referrer: referrer }: The written state never meets the forbidden configuration.

## Advisory: refusals that duplicate a constraint

None.

## Advisories that the tableau could not decide

None.

## Constraints that the tableau cannot read

None.
