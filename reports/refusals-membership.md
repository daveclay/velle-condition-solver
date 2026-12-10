# Refusals: membership

A constraint is a `never` or a `requires` over a kept shape, and the constraint must hold in the settled state at the end of a transaction. A required reference that points at a record also holds that record in place. A rule can write a state that a constraint refuses. Velle then rolls the whole transaction back, including the act that started the transaction, and keeps no record of the refusal. A prohibition over a transient act is different: Velle checks the prohibition once, when the act arrives, so no rule can break the prohibition. For each rule and each constraint that the rule moves, the tableau asked whether the state that the rule writes can meet the forbidden configuration, starting from a state that the rule can read with the trigger of the rule holding.

## Summary

| answer | questions |
|---|---|
| error | 0 |
| may roll back | 0 |
| could not tell | 0 |
| safe | 4 |

The tableau took 2 ms.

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
| AdmitMember | 1: never SelfReferral | the creation of a Member record from { name: name, signupEmail: signupEmail, plan: plan, referredBy: referredBy } | all |
| AdmitMember | 4: never (Member where count(OpenDelinquencyFlag where member == this) > 1) | the creation of a Member record from { name: name, signupEmail: signupEmail, plan: plan, referredBy: referredBy } | all |
| OpenDelinquencyEpisode | 4: never (Member where count(OpenDelinquencyFlag where member == this) > 1) | the creation of a DelinquencyFlag record from { member: this, flaggedOn: today } | between |
| CloseDelinquencyEpisode | 4: never (Member where count(OpenDelinquencyFlag where member == this) > 1) | creating DelinquencyResolution records | between |

## Constraints that the tableau cannot read

None.
