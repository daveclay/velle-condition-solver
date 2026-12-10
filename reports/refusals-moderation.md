# Refusals: moderation

A constraint is a `never` or a `requires` over a kept shape, and the constraint must hold in the settled state at the end of a transaction. A required reference that points at a record also holds that record in place. A rule can write a state that a constraint refuses. Velle then rolls the whole transaction back, including the act that started the transaction, and keeps no record of the refusal. A prohibition over a transient act is different: Velle checks the prohibition once, when the act arrives, so no rule can break the prohibition. For each rule and each constraint that the rule moves, the tableau asked whether the state that the rule writes can meet the forbidden configuration, starting from a state that the rule can read with the trigger of the rule holding.

## Summary

| answer | questions |
|---|---|
| error | 1 |
| may roll back | 0 |
| could not tell | 0 |
| safe | 1 |

The tableau took 1 ms.

## Errors

Each rule below can leave a state that a constraint refuses, and no rule that the rule sets off changes what the constraint reads, so the transaction rolls back.

- **ApplyHandOver**, through the deletion of departing, against required reference Payout.seller, which holds a Seller record.
  The rule can leave a state that the constraint refuses. No rule that the rule sets off changes what the constraint reads, so the transaction rolls back.

  A state that the tableau found (the state before the write, with the act and the records that the rule reads):

  ```
  #0 HandOverAndClose (this): departing=#1, successor=#1
  #1 Seller (this.successor): name="text 1"
  ```

## May roll back

None.

## Could not tell

None.

## Safe

For each pair below, the tableau showed that the written state never meets the forbidden configuration, given the state that the rule reads.

| rule | constraint | write | state read |
|---|---|---|---|
| ApplyClose | required reference Payout.seller, which holds a Seller record | the deletion of seller | all |

## Advisory: constraints that the rules already guarantee

None.

## Advisory: refusals that duplicate a constraint

None.

## Advisories that the tableau could not decide

None.

## Constraints that the tableau cannot read

None.
