# Refusals: 06-payments-positive

A constraint is a `never` or a `requires` over a kept shape, and the constraint must hold in the settled state at the end of a transaction. A required reference that points at a record also holds that record in place. A rule can write a state that a constraint refuses, and Velle then rolls the whole transaction back, including the act that started the transaction, and keeps no record of the refusal. A prohibition over a transient act is different: Velle checks the prohibition once, when the act arrives, so no rule can break the prohibition. For each rule and each constraint that the rule moves, the tableau asked two questions, starting from a state that the rule can read with the trigger of the rule holding. The first question is whether the state that the rule writes can meet the forbidden configuration. When the answer is yes, the second question is whether the rule can also write a state outside the forbidden configuration. A spec is invalid only when the spec contradicts itself whatever the input, so only a rule for which the second answer is no is an error: every firing of the rule leaves a state that the constraint refuses, and the rule can never succeed. When the second answer is yes, some input is refused when the transaction ends instead of at the door. Whether that matters depends on what the author wanted, so the report only says which inputs are refused and by which constraint.

## Summary

| answer | questions |
|---|---|
| error | 0 |
| every firing rolls back unless repaired | 0 |
| inputs refused at transaction end | 0 |
| rule can never fire | 0 |
| could not tell | 0 |
| safe | 1 |

The tableau took 46 ms.

## Errors

None.

## Every firing rolls back unless repaired

None.

## Inputs refused when the transaction ends

None.

## Could not tell

None.

## Rules that can never fire

None.

## Safe

For each pair below, the tableau showed that the written state never meets the forbidden configuration, given the state that the rule reads.

| rule | constraint | write | state read |
|---|---|---|---|
| RecordPayment | 3: never (Payment where amount <= 0) | the creation of a Payment record from { invoice: invoice, amount: amount } | all |

## Advisory: constraints that the rules already guarantee

Each constraint below holds in every settled state because of the rules alone. Every rule that creates a record of the constrained shape gives the new record values outside the forbidden configuration, and every other write that can move the constraint keeps the record outside the forbidden configuration. The proof never used the constraint itself as a fact about the state after a write. A redundant constraint is not an error. The constraint still keeps the promise if a later change to the rules breaks the guarantee, and the constraint tells a reader of the spec what the author intends. The proof may rest on a refusal at the door, as on every other prohibition that holds before the write, so a constraint and the refusal that the constraint rests on should not both be removed.

- **3: never (Payment where amount <= 0)**
  Records are created by RecordPayment.
  - RecordPayment, through the creation of a Payment record from { invoice: invoice, amount: amount }: The written state never meets the forbidden configuration.

## Advisory: refusals that duplicate a constraint

Each refusal below turns away only acts that would end in a refused state anyway. For each act that breaks the refusal, the named rule runs when the act arrives, the rule writes a state that the named constraint refuses, and no rule repairs the state, so the transaction would roll back. Keeping the refusal can still be good style, because a refusal at the door gives a clean answer instead of a rollback. The refusal may be the very guard that a guaranteed constraint above rests on, so the refusal and that constraint should not both be removed.

- **2: never (SubmitPayment where amount <= 0)** over the act SubmitPayment: the rule RecordPayment, through the creation of a Payment record from { invoice: invoice, amount: amount }, breaks the constraint 3: never (Payment where amount <= 0).

## Advisories that the tableau could not decide

None.

## Constraints that the tableau cannot read

None.
