# Refusals: permit-quota-boundary

A constraint is a `never` or a `requires` over a kept shape, and the constraint must hold in the settled state at the end of a transaction. A required reference that points at a record also holds that record in place. A rule can write a state that a constraint refuses, and Velle then rolls the whole transaction back, including the act that started the transaction, and keeps no record of the refusal. A prohibition over a transient act is different: Velle checks the prohibition once, when the act arrives, so no rule can break the prohibition. For each rule and each constraint that the rule moves, the tableau asked two questions, starting from a state that the rule can read with the trigger of the rule holding. The first question is whether the state that the rule writes can meet the forbidden configuration. When the answer is yes, the second question is whether the rule can also write a state outside the forbidden configuration. A spec is invalid only when the spec contradicts itself whatever the input, so only a rule for which the second answer is no is an error: every firing of the rule leaves a state that the constraint refuses, and the rule can never succeed. When the second answer is yes, some input is refused when the transaction ends instead of at the door, and the report sorts those inputs by what the author probably expected. The report lists two kinds by default, because the author may not have seen them coming. In the first kind, a refusal of the act checks a value that the constraint also reads, and some inputs pass that refusal and are still refused at the end. In the second kind, no refusal reads the value, although the constraint depends only on fields of the act and on literals, so the door could decide the answer from the input alone. Every other input that is refused at the end depends on the books, for example on a key, a count, a held reference, or a field of another record. Such a refusal cannot move to the door, and a spec often means it. The report counts those inputs and lists them only when the command runs with `--all-inputs`. None of these cases is an error.

## Summary

| answer | questions |
|---|---|
| error | 0 |
| inputs refused at transaction end: door refusal with a gap | 0 |
| inputs refused at transaction end: value check that the door could make | 0 |
| inputs refused at transaction end: depend on the books | 0 |
| rule can never fire | 0 |
| could not tell | 8 |
| safe | 4 |

The tableau took 3 ms.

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

- **CountEntry**, through the writes of the rule and of its consequences, against 2: never (Permit where (used >= quota) and (not suspended)).
  The rule sets off Reinstate, Suspend, which moves what the constraint reads, so the end state depends on the consequences. The path is cut here, because the first version follows only one consequence that fires for the record that the rule writes: 2 rules that the rule sets off move the constraint (Reinstate, Suspend).
- **CountEntry**, through the writes of the rule and of its consequences, against 3: never (Permit where (used < quota) and suspended).
  The rule sets off Reinstate, Suspend, which moves what the constraint reads, so the end state depends on the consequences. The path is cut here, because the first version follows only one consequence that fires for the record that the rule writes: 2 rules that the rule sets off move the constraint (Reinstate, Suspend).
- **CountEntry**, through the writes of the rule and of its consequences, against 4: never (Entry where permit.suspended).
  The rule sets off Reinstate, Suspend, which moves what the constraint reads, so the end state depends on the consequences. The path is cut here, because the first version follows only one consequence that fires for the record that the rule writes: 2 rules that the rule sets off move the constraint (Reinstate, Suspend).
- **Suspend**, through the writes of the rule and of its consequences, against 4: never (Entry where permit.suspended).
  The rule sets off Reinstate, which moves what the constraint reads, so the end state depends on the consequences. The path is cut here, because the first version follows only one consequence that fires for the record that the rule writes: the constraint reads the field Permit.suspended of a record that it reaches through another record or a collection.
- **ApplyReset**, through the writes of the rule and of its consequences, against 2: never (Permit where (used >= quota) and (not suspended)).
  The rule sets off Reinstate, Suspend, which moves what the constraint reads, so the end state depends on the consequences. The path is cut here, because the first version follows only one consequence that fires for the record that the rule writes: 2 rules that the rule sets off move the constraint (Reinstate, Suspend).
- **ApplyReset**, through the writes of the rule and of its consequences, against 3: never (Permit where (used < quota) and suspended).
  The rule sets off Reinstate, Suspend, which moves what the constraint reads, so the end state depends on the consequences. The path is cut here, because the first version follows only one consequence that fires for the record that the rule writes: 2 rules that the rule sets off move the constraint (Reinstate, Suspend).
- **ApplyReset**, through the writes of the rule and of its consequences, against 4: never (Entry where permit.suspended).
  The rule sets off Reinstate, Suspend, which moves what the constraint reads, so the end state depends on the consequences. The path is cut here, because the first version follows only one consequence that fires for the record that the rule writes: 2 rules that the rule sets off move the constraint (Reinstate, Suspend).
- **Reinstate**, through the writes of the rule and of its consequences, against 4: never (Entry where permit.suspended).
  The rule sets off Suspend, which moves what the constraint reads, so the end state depends on the consequences. The path is cut here, because the first version follows only one consequence that fires for the record that the rule writes: the constraint reads the field Permit.suspended of a record that it reaches through another record or a collection.

## Rules that can never fire

None.

## Safe

For each pair below, the tableau showed that the written state never meets the forbidden configuration, given the state that the rule reads.

| rule | constraint | write | state read |
|---|---|---|---|
| Suspend | 2: never (Permit where (used >= quota) and (not suspended)) | the assignment suspended = true, and the consequence Reinstate | between |
| Suspend | 3: never (Permit where (used < quota) and suspended) | the assignment suspended = true, and the consequence Reinstate | between |
| Reinstate | 2: never (Permit where (used >= quota) and (not suspended)) | the assignment suspended = false, and the consequence Suspend | between |
| Reinstate | 3: never (Permit where (used < quota) and suspended) | the assignment suspended = false, and the consequence Suspend | between |

## Bounds proven from the rules

Each bound below holds for every record of the shape in every state that the acts and the rules can produce, between the commits of a transaction too, although no prohibition states the bound. The proof is by induction: every way that a record of the shape comes to exist gives the field a value within the bound, and every write to the field keeps the bound when the old value meets the bound. A write that keeps the bound is asked with the trigger of the rule and the state that the rule reads. The questions above use each bound as a fact about the records involved, in the same way as a prohibition, and an example of the report meets every bound that the question used. A bound that is proven late may rest on a bound that is proven earlier.

- **Permit.quota >= 1**
  - Creator: the act Permit: the prohibitions about Permit give quota >= 1.
  - Writer: no rule writes Permit.quota.

Fields that start at a constant, where the bound at the constant was tried and not proven (3 candidates in all were not proven):

- Permit.used >= 0: the act Permit can carry any value that the prohibitions about Permit allow, and no prohibition states Permit.used >= 0.
- Permit.used <= 0: the act Permit can carry any value that the prohibitions about Permit allow, and no prohibition states Permit.used <= 0.

## Advisory: constraints that the rules already guarantee

None.

## Advisory: refusals that duplicate a constraint

None.

## Advisories that the tableau could not decide

None.

## Constraints that the tableau cannot read

None.
