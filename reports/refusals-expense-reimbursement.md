# Refusals: expense-reimbursement

A constraint is a `never` or a `requires` over a kept shape, and the constraint must hold in the settled state at the end of a transaction. A required reference that points at a record also holds that record in place. A rule can write a state that a constraint refuses, and Velle then rolls the whole transaction back, including the act that started the transaction, and keeps no record of the refusal. A prohibition over a transient act is different: Velle checks the prohibition once, when the act arrives, so no rule can break the prohibition. For each rule and each constraint that the rule moves, the tableau asked two questions, starting from a state that the rule can read with the trigger of the rule holding. The first question is whether the state that the rule writes can meet the forbidden configuration. When the answer is yes, the second question is whether the rule can also write a state outside the forbidden configuration. A spec is invalid only when the spec contradicts itself whatever the input, so only a rule for which the second answer is no is an error: every firing of the rule leaves a state that the constraint refuses, and the rule can never succeed. When the second answer is yes, some input is refused when the transaction ends instead of at the door, and the report sorts those inputs by what the author probably expected. The report lists two kinds by default, because the author may not have seen them coming. In the first kind, a refusal of the act checks a value that the constraint also reads, and some inputs pass that refusal and are still refused at the end. In the second kind, no refusal reads the value, although the constraint depends only on fields of the act and on literals, so the door could decide the answer from the input alone. Every other input that is refused at the end depends on the books, for example on a key, a count, a held reference, or a field of another record. Such a refusal cannot move to the door, and a spec often means it. The report counts those inputs and lists them only when the command runs with `--all-inputs`. None of these cases is an error.

## Summary

| answer | questions |
|---|---|
| error | 2 |
| inputs refused at transaction end: door refusal with a gap | 0 |
| inputs refused at transaction end: value check that the door could make | 0 |
| inputs refused at transaction end: depend on the books | 0 |
| rule can never fire | 0 |
| could not tell | 0 |
| safe | 0 |
| writes against undeletable and frozen: error | 0 |
| writes against undeletable and frozen: could not tell | 0 |
| writes against undeletable and frozen: safe | 0 |

The tableau took 4 ms. The witness searches added 8 ms (at most 8 steps and 10 seconds for each search).

The witness rule: an error or a scheduled error stays an error only when a sequence of transactions from empty books, run by the concrete run, reaches a state from which the finding ends forbidden. The sequence is the witness, and the sections below show the witness as the proof. A finding without a witness becomes "could not tell", with the reason that stopped the search. No finding of this spec was turned into "could not tell" in this way.

## Errors

For each rule below, every firing ends its transaction in a state that a constraint refuses, on every path through the consequences that the tableau followed, and no rule that may still be waiting to run in the same transaction moves what the constraint reads, so the rule can never succeed. Each error also has a witness: a sequence of transactions from empty books that reaches a firing of the rule, so the error is not a state that no act can produce.

- **Approve**, through the creation of a Approval record from { claim: this }, and the consequence Reimburse, against 1: never (Claim where (exists Reimbursement for this) and (not (exists Receipt for this))).
  On every one of the 2 paths through the consequences, the transaction ends in a state that the constraint refuses, so the rule can never succeed and the spec contradicts itself whatever the input. The path that the example takes: Approve fires for the record that the rule is about; Reimburse fires for the record that the rule is about; Reimburse does not fire for the record that the rule is about. The rules that the tree followed are Reimburse.

  Witness: a sequence of 1 transaction from empty books, each run by the concrete run, reaches a state from which this firing ends forbidden (8 ms):

  ```
  1. act Claim #0 {employee="text 1", amount=0}
  The last step settles with the constraint broken:
    1: never (Claim where (exists Reimbursement for this) and (not (exists Receipt for this))): broken by #0
  ```

  A state that the tableau found (the state before the write, with the act and the records that the rule reads):

  ```
  #0 Claim (this): employee="text 1", amount=0
  ```

  Confirmed by the concrete run: the transaction settles with the constraint broken.

  The concrete run of the whole transaction on this example:

  ```
  settled
  firings:
    Approve for #0 (Claim)
      Reimburse for #0 (Claim)
  settled state:
    #0 Claim (this): employee="text 1", amount=0
    #1 Approval (created by the rule): claim=#0
    #2 Reimbursement (created by the rule): claim=#0
  broken constraints:
    1: never (Claim where (exists Reimbursement for this) and (not (exists Receipt for this))): broken by #0
  ```
- **Reimburse**, through the creation of a Reimbursement record from { claim: this }, against 1: never (Claim where (exists Reimbursement for this) and (not (exists Receipt for this))).
  Every firing of the rule leaves a state that the constraint refuses, and no rule that the rule sets off changes what the constraint reads, so the rule can never succeed.

  Witness: a sequence of 1 transaction from empty books, each run by the concrete run, reaches a state from which this firing ends forbidden (0 ms):

  ```
  1. act Claim #0 {employee="text 1", amount=0}
  The last step settles with the constraint broken:
    1: never (Claim where (exists Reimbursement for this) and (not (exists Receipt for this))): broken by #0
  ```

  A state that the tableau found (the state before the write, with the act and the records that the rule reads):

  ```
  #0 Claim (this): employee="text 1", amount=0
  #1 Approval (an Approval of this): claim=#0
  ```

  Checked by the evaluator: the example meets every prohibition and every proven bound that the question used as a fact, and the trigger of the rule, and after the writes of the rule are applied, the refused state holds.

  Confirmed by the concrete run: the transaction settles with the constraint broken.

  The concrete run of the whole transaction on this example:

  ```
  settled
  firings:
    Reimburse for #0 (Claim)
  settled state:
    #0 Claim (this): employee="text 1", amount=0
    #1 Approval (an Approval of this): claim=#0
    #2 Reimbursement (created by the rule): claim=#0
  broken constraints:
    1: never (Claim where (exists Reimbursement for this) and (not (exists Receipt for this))): broken by #0
  ```

## Scheduled rules: a firing can end in a forbidden state

None.

## Inputs that the door check leaves to the end of the transaction: a refusal with a gap

None.

## Inputs that the door check leaves to the end of the transaction: a value check that the door could make

None.

## Inputs refused when the transaction ends because of the books

None.

## Could not tell

None.

## Rules that can never fire

None.

## Writes that an undeletable or frozen refinement forbids

A refinement can declare `undeletable`, which forbids every rule to delete a record while the record is a member, and `frozen`, which forbids every rule to write the named fields (or every stored field, for a bare `frozen`) of a record that was a member before the commit. These gates limit what the rules may do. They do not describe a state that an act is refused into, so the test is strict: one firing of a rule that meets a member is an error, even when other firings of the rule write harmlessly. Only a firing that can happen counts. Membership is judged in the state that the firing reads, so the question for the tableau is whether the trigger of the rule can hold together with membership in the refinement. When the tableau says no, the write is safe. Otherwise the finding is a suspected error, and it is an error only when the witness search finds a sequence of transactions from empty books that reaches a state in which the rule fires on a member.

This spec has no write that a gate could forbid.

## Safe

None.

## Bounds proven from the rules

None.

## Advisory: constraints that the rules already guarantee

None.

## Advisory: refusals that duplicate a constraint

None.

## Advisories that the tableau could not decide

None.

## Constraints that the tableau cannot read

None.
