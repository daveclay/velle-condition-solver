# Refusals: overdraft-cover-chain

A constraint is a `never` or a `requires` over a kept shape, and the constraint must hold in the settled state at the end of a transaction. A required reference that points at a record also holds that record in place. A rule can write a state that a constraint refuses, and Velle then rolls the whole transaction back, including the act that started the transaction, and keeps no record of the refusal. A prohibition over a transient act is different: Velle checks the prohibition once, when the act arrives, so no rule can break the prohibition. For each rule and each constraint that the rule moves, the tableau asked two questions, starting from a state that the rule can read with the trigger of the rule holding. The first question is whether the state that the rule writes can meet the forbidden configuration. When the answer is yes, the second question is whether the rule can also write a state outside the forbidden configuration. A spec is invalid only when the spec contradicts itself whatever the input, so only a rule for which the second answer is no is an error: every firing of the rule leaves a state that the constraint refuses, and the rule can never succeed. When the second answer is yes, some input is refused when the transaction ends instead of at the door, and the report sorts those inputs by what the author probably expected. The report lists two kinds by default, because the author may not have seen them coming. In the first kind, a refusal of the act checks a value that the constraint also reads, and some inputs pass that refusal and are still refused at the end. In the second kind, no refusal reads the value, although the constraint depends only on fields of the act and on literals, so the door could decide the answer from the input alone. Every other input that is refused at the end depends on the books, for example on a key, a count, a held reference, or a field of another record. Such a refusal cannot move to the door, and a spec often means it. The report counts those inputs and lists them only when the command runs with `--all-inputs`. None of these cases is an error.

## Summary

| answer | questions |
|---|---|
| error | 0 |
| inputs refused at transaction end: door refusal with a gap | 0 |
| inputs refused at transaction end: value check that the door could make | 0 |
| inputs refused at transaction end: depend on the books | 0 |
| rule can never fire | 0 |
| could not tell | 2 |
| safe | 1 |

The tableau took 0 ms.

## Errors

None.

## Scheduled rules: a firing can end in a forbidden state

None.

## Inputs that the door check leaves to the end of the transaction: a refusal with a gap

None.

## Inputs that the door check leaves to the end of the transaction: a value check that the door could make

None.

## Inputs refused when the transaction ends because of the books

None.

## Could not tell

For each rule below, the tableau could not decide, and the reason says what stopped the tableau.

- **ApplyWithdrawal**, through the writes of the rule and of its consequences, against 1: never (Account where balance < 0).
  The rule sets off CoverShortfall, which moves what the constraint reads, so the end state depends on the consequences. The path is cut here, because the first version follows only one consequence that fires for the record that the rule writes: the rule CoverShortfall is set off only by a later commit of the cascade.
- **OpenOverdraft**, through the writes of the rule and of its consequences, against 1: never (Account where balance < 0).
  The rule sets off CoverShortfall, which moves what the constraint reads, so the end state depends on the consequences. The path is cut here, because the first version follows only one consequence that fires for the record that the rule writes: the rule OpenOverdraft creates OverdraftLoan records, and CoverShortfall may fire for a created record.

## Rules that can never fire

None.

## Safe

For each pair below, the tableau showed that the written state never meets the forbidden configuration, given the state that the rule reads.

| rule | constraint | write | state read |
|---|---|---|---|
| CoverShortfall | 1: never (Account where balance < 0) | the assignment account.balance = 0 | between |

## Bounds proven from the rules

None.

Fields that start at a constant, where the bound at the constant was tried and not proven (2 candidates in all were not proven):

- Account.balance >= 0: the rule ApplyWithdrawal assigns account.balance = account.balance - amount, which can break the bound.
- Account.balance <= 0: the act Account can carry any value that the prohibitions about Account allow, and no prohibition states Account.balance <= 0.

## Advisory: constraints that the rules already guarantee

None.

## Advisory: refusals that duplicate a constraint

None.

## Advisories that the tableau could not decide

None.

## Constraints that the tableau cannot read

None.
