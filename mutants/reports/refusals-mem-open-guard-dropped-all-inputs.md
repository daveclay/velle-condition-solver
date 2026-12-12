# Refusals: mem-open-guard-dropped

A constraint is a `never` or a `requires` over a kept shape, and the constraint must hold in the settled state at the end of a transaction. A required reference that points at a record also holds that record in place. A rule can write a state that a constraint refuses, and Velle then rolls the whole transaction back, including the act that started the transaction, and keeps no record of the refusal. A prohibition over a transient act is different: Velle checks the prohibition once, when the act arrives, so no rule can break the prohibition. For each rule and each constraint that the rule moves, the tableau asked two questions, starting from a state that the rule can read with the trigger of the rule holding. The first question is whether the state that the rule writes can meet the forbidden configuration. When the answer is yes, the second question is whether the rule can also write a state outside the forbidden configuration. A spec is invalid only when the spec contradicts itself whatever the input, so only a rule for which the second answer is no is an error: every firing of the rule leaves a state that the constraint refuses, and the rule can never succeed. When the second answer is yes, some input is refused when the transaction ends instead of at the door, and the report sorts those inputs by what the author probably expected. The report lists two kinds by default, because the author may not have seen them coming. In the first kind, a refusal of the act checks a value that the constraint also reads, and some inputs pass that refusal and are still refused at the end. In the second kind, no refusal reads the value, although the constraint depends only on fields of the act and on literals, so the door could decide the answer from the input alone. Every other input that is refused at the end depends on the books, for example on a key, a count, a held reference, or a field of another record. Such a refusal cannot move to the door, and a spec often means it. The report counts those inputs and lists them only when the command runs with `--all-inputs`. None of these cases is an error.

## Summary

| answer | questions |
|---|---|
| error | 0 |
| inputs refused at transaction end: door refusal with a gap | 0 |
| inputs refused at transaction end: value check that the door could make | 0 |
| inputs refused at transaction end: depend on the books | 1 |
| error: a scheduled firing can end in a forbidden state | 2 |
| rule can never fire | 0 |
| could not tell | 0 |
| safe | 3 |

The tableau took 1134 ms.

## Errors

None.

## Scheduled rules: a firing can end in a forbidden state

A rule that names a schedule is fired by a tick with nobody waiting for the answer, and a refused firing comes back at every tick until someone fixes the record or the spec. So the report holds such a rule to the strict test: the rule is an error as soon as one firing can end the transaction in a state that a constraint forbids. The transaction of a tick is the firing of the rule for a record that meets the condition of the rule on settled books (every constraint holds), plus every consequence that fires on commit, depth first, until nothing fires. Only the settled end state counts. Each case below has an example from the tableau and a concrete run of the whole transaction on that example, made without the tableau. The books of an example meet the shapes and the prohibitions and nothing more, so an example may hold a state that no act and no rule can produce.

- **ApplyDeposit**, through the assignment member.balance = member.balance + amount; the assignment this.applied = true, and the consequences CloseDelinquencyEpisode, OpenDelinquencyEpisode, against 4: never (Member where count(OpenDelinquencyFlag where member == this) > 1).
  The rule names a schedule, so a tick fires the rule with nobody waiting for the answer. A firing for a record that meets the condition of the rule on settled books can end the transaction of the tick in a state that the constraint refuses. The path that does so: ApplyDeposit fires for the record that the rule is about; OpenDelinquencyEpisode fires for the record this.member; CloseDelinquencyEpisode does not fire for the record this.member. The rules that the tree followed are CloseDelinquencyEpisode, OpenDelinquencyEpisode.

  An example of the books and of the record that the tick fires the rule for (record #0 is the record):

  ```
  #0 Deposit (this): amount=-1, applied=false, member=#1
  #1 Member (this.member): name="text 1", signupEmail="text 2", joinedOn=2024-10-04T00:00, lastChangedOn=2024-10-04T00:00, balance=0, lowestBalance=0, visitCount=0, suspended=false, engagementScore=0, referredBy=none
  #2 DelinquencyFlag (a DelinquencyFlag of this.member): flaggedOn=2024-10-04, member=#1
  ```

  The concrete run of the whole transaction on this example:

  ```
  settled
  firings:
    ApplyDeposit for #0 (Deposit)
      TrackLowestBalance for #1 (Member)
      OpenDelinquencyEpisode for #1 (Member)
  settled state:
    #0 Deposit (this): amount=-1, applied=true, member=#1
    #1 Member (this.member): name="text 1", signupEmail="text 2", joinedOn=2024-10-04T00:00, lastChangedOn=2024-10-04T00:00, balance=-1, lowestBalance=-1, visitCount=0, suspended=false, engagementScore=0, referredBy=none
    #2 DelinquencyFlag (a DelinquencyFlag of this.member): flaggedOn=2024-10-04, member=#1
    #3 DelinquencyFlag (created by the rule): flaggedOn=2024-10-04, member=#1
  broken constraints:
    4: never (Member where count(OpenDelinquencyFlag where member == this) > 1): broken by #1
  ```

  Confirmed by the concrete run: the transaction settles with the constraint broken.
- **ApplyCharge**, through the assignment member.balance = member.balance - amount; the creation of a ChargeApplication record from { charge: this, appliedOn: now }, and the consequences CloseDelinquencyEpisode, OpenDelinquencyEpisode, against 4: never (Member where count(OpenDelinquencyFlag where member == this) > 1).
  The rule names a schedule, so a tick fires the rule with nobody waiting for the answer. A firing for a record that meets the condition of the rule on settled books can end the transaction of the tick in a state that the constraint refuses. The path that does so: ApplyCharge fires for the record that the rule is about; OpenDelinquencyEpisode fires for the record this.member; CloseDelinquencyEpisode does not fire for the record this.member. The rules that the tree followed are CloseDelinquencyEpisode, OpenDelinquencyEpisode.

  An example of the books and of the record that the tick fires the rule for (record #0 is the record):

  ```
  #0 Charge (this): amount=1, reference="text 1", requestedOn=2024-10-04, member=#1
  #1 Member (this.member): name="text 2", signupEmail="text 3", joinedOn=2024-10-04T00:00, lastChangedOn=2024-10-04T00:00, balance=0, lowestBalance=0, visitCount=0, suspended=false, engagementScore=0, referredBy=none
  #2 DelinquencyFlag (a DelinquencyFlag of this.member): flaggedOn=2024-10-04, member=#1
  ```

  The concrete run of the whole transaction on this example:

  ```
  settled
  firings:
    ApplyCharge for #0 (Charge)
      TrackLowestBalance for #1 (Member)
      OpenDelinquencyEpisode for #1 (Member)
  settled state:
    #0 Charge (this): amount=1, reference="text 1", requestedOn=2024-10-04, member=#1
    #1 Member (this.member): name="text 2", signupEmail="text 3", joinedOn=2024-10-04T00:00, lastChangedOn=2024-10-04T00:00, balance=-1, lowestBalance=-1, visitCount=0, suspended=false, engagementScore=0, referredBy=none
    #2 DelinquencyFlag (a DelinquencyFlag of this.member): flaggedOn=2024-10-04, member=#1
    #3 ChargeApplication (created by the rule): appliedOn=2024-10-04T12:00, charge=#0
    #4 DelinquencyFlag (created by the rule): flaggedOn=2024-10-04, member=#1
  broken constraints:
    4: never (Member where count(OpenDelinquencyFlag where member == this) > 1): broken by #1
  ```

  Confirmed by the concrete run: the transaction settles with the constraint broken.

## Inputs that the door check leaves to the end of the transaction: a refusal with a gap

None.

## Inputs that the door check leaves to the end of the transaction: a value check that the door could make

None.

## Inputs refused when the transaction ends because of the books

Each input described below is refused when the transaction ends, by the named constraint, instead of at the door. The refusal depends on the books (a key, a count, a held reference, a field of another record, or the clock), so the door cannot decide the answer from the input alone. Other inputs that set off the same rule succeed, unless the text says that the tableau could not tell. These cases are not errors.

- **OpenDelinquencyEpisode**, through the creation of a DelinquencyFlag record from { member: this, flaggedOn: today }, against 4: never (Member where count(OpenDelinquencyFlag where member == this) > 1).
  An input that sets off the rule and leaves a state that the constraint refuses is refused when the transaction ends, by the constraint. Some other firing of the rule succeeds.

  An example of such an input (the state before the write, with the act and the records that the rule reads):

  ```
  #0 Member (this): name="text 1", signupEmail="text 2", joinedOn=2024-10-04T00:00, lastChangedOn=2024-10-04T00:00, balance=-1, lowestBalance=0, visitCount=0, suspended=false, engagementScore=0, referredBy=none
  #1 DelinquencyFlag (a DelinquencyFlag of this): flaggedOn=2024-10-04, member=#0
  ```

  Checked by the evaluator: the example meets every prohibition and every proven bound that the question used as a fact, and the trigger of the rule, and after the writes of the rule are applied, the refused state holds.

  Confirmed by the concrete run: the transaction settles with the constraint broken.

  An example of an input that sets off the rule and is not refused at the end (the state before the write, with the act and the records that the rule reads):

  ```
  #0 Member (this): name="text 1", signupEmail="text 2", joinedOn=2024-10-04T00:00, lastChangedOn=2024-10-04T00:00, balance=-1, lowestBalance=0, visitCount=0, suspended=false, engagementScore=0, referredBy=none
  ```

  Checked by the evaluator: the example meets every prohibition and every proven bound that the question used as a fact, and the trigger of the rule, and after the writes of the rule are applied, the state is not refused.

  Confirmed by the concrete run: the transaction settles without breaking the constraint anew.

## Could not tell

None.

## Rules that can never fire

None.

## Safe

For each pair below, the tableau showed that the written state never meets the forbidden configuration, given the state that the rule reads.

| rule | constraint | write | state read |
|---|---|---|---|
| AdmitMember | 1: never SelfReferral | the creation of a Member record from { name: name, signupEmail: signupEmail, plan: plan, referredBy: referredBy } | all |
| AdmitMember | 4: never (Member where count(OpenDelinquencyFlag where member == this) > 1) | the creation of a Member record from { name: name, signupEmail: signupEmail, plan: plan, referredBy: referredBy }, and the consequences that the tree follows | all |
| CloseDelinquencyEpisode | 4: never (Member where count(OpenDelinquencyFlag where member == this) > 1) | creating DelinquencyResolution records | between |

## Bounds proven from the rules

Each bound below holds for every record of the shape in every state that the acts and the rules can produce, between the commits of a transaction too, although no prohibition states the bound. The proof is by induction: every way that a record of the shape comes to exist gives the field a value within the bound, and every write to the field keeps the bound when the old value meets the bound. A write that keeps the bound is asked with the trigger of the rule and the state that the rule reads. The questions above use each bound as a fact about the records involved, in the same way as a prohibition, and an example of the report meets every bound that the question used. A bound that is proven late may rest on a bound that is proven earlier.

- **Member.lowestBalance <= 0**
  - Creator: rule AdmitMember creates Member with the starting value 0, which never breaks the bound.
  - Writer: rule TrackLowestBalance assigns this.lowestBalance = min(this.lowestBalance, this.balance), which keeps the bound when the old value meets the bound.

- **Member.visitCount >= 0**
  - Creator: rule AdmitMember creates Member with the starting value 0, which never breaks the bound.
  - Writer: rule CountVisit assigns member.visitCount = member.visitCount + 1, which keeps the bound when the old value meets the bound.

- **Member.engagementScore >= 0**
  - Creator: rule AdmitMember creates Member with the starting value 0, which never breaks the bound.
  - Writer: rule ScoreEngagement assigns this.engagementScore = count(visits), which keeps the bound when the old value meets the bound.

- **Visit.minutes >= 0**
  - Creator: the act Visit: the prohibitions about Visit give minutes >= 0.
  - Writer: no rule writes Visit.minutes.

Fields that start at a constant, where the bound at the constant was tried and not proven (8 candidates in all were not proven):

- Member.balance >= 0: the rule ApplyDeposit assigns member.balance = member.balance + amount, which can break the bound.
- Member.balance <= 0: the rule ApplyDeposit assigns member.balance = member.balance + amount, which can break the bound.
- Member.lowestBalance >= 0: the rule TrackLowestBalance assigns this.lowestBalance = min(this.lowestBalance, this.balance), which can break the bound.
- Member.visitCount <= 0: the rule CountVisit assigns member.visitCount = member.visitCount + 1, which can break the bound.
- Member.engagementScore <= 0: the rule ScoreEngagement assigns this.engagementScore = count(visits), which can break the bound.

## Advisory: constraints that the rules already guarantee

Each constraint below holds in every settled state because of the rules alone. Every rule that creates a record of the constrained shape gives the new record values outside the forbidden configuration, and every other write that can move the constraint keeps the record outside the forbidden configuration. The proof never used the constraint itself as a fact about the state after a write. A redundant constraint is not an error. The constraint still keeps the promise if a later change to the rules breaks the guarantee, and the constraint tells a reader of the spec what the author intends. The proof may rest on a refusal at the door, as on every other prohibition that holds before the write, so a constraint and the refusal that the constraint rests on should not both be removed.

- **1: never SelfReferral**
  Records are created by AdmitMember.
  - AdmitMember, through the creation of a Member record from { name: name, signupEmail: signupEmail, plan: plan, referredBy: referredBy }: The written state never meets the forbidden configuration.

## Advisory: refusals that duplicate a constraint

None.

## Advisories that the tableau could not decide

None.

## Constraints that the tableau cannot read

None.
