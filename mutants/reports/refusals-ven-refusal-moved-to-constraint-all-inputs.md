# Refusals: ven-refusal-moved-to-constraint

A constraint is a `never` or a `requires` over a kept shape, and the constraint must hold in the settled state at the end of a transaction. A required reference that points at a record also holds that record in place. A rule can write a state that a constraint refuses, and Velle then rolls the whole transaction back, including the act that started the transaction, and keeps no record of the refusal. A prohibition over a transient act is different: Velle checks the prohibition once, when the act arrives, so no rule can break the prohibition. For each rule and each constraint that the rule moves, the tableau asked two questions, starting from a state that the rule can read with the trigger of the rule holding. The first question is whether the state that the rule writes can meet the forbidden configuration. When the answer is yes, the second question is whether the rule can also write a state outside the forbidden configuration. A spec is invalid only when the spec contradicts itself whatever the input, so only a rule for which the second answer is no is an error: every firing of the rule leaves a state that the constraint refuses, and the rule can never succeed. When the second answer is yes, some input is refused when the transaction ends instead of at the door, and the report sorts those inputs by what the author probably expected. The report lists two kinds by default, because the author may not have seen them coming. In the first kind, a refusal of the act checks a value that the constraint also reads, and some inputs pass that refusal and are still refused at the end. In the second kind, no refusal reads the value, although the constraint depends only on fields of the act and on literals, so the door could decide the answer from the input alone. Every other input that is refused at the end depends on the books, for example on a key, a count, a held reference, or a field of another record. Such a refusal cannot move to the door, and a spec often means it. The report counts those inputs and lists them only when the command runs with `--all-inputs`. None of these cases is an error.

## Summary

| answer | questions |
|---|---|
| error | 0 |
| inputs refused at transaction end: door refusal with a gap | 0 |
| inputs refused at transaction end: value check that the door could make | 1 |
| inputs refused at transaction end: depend on the books | 1 |
| rule can never fire | 0 |
| could not tell | 0 |
| safe | 0 |

The tableau took 129 ms.

## Errors

None.

## Scheduled rules: a firing can end in a forbidden state

None.

## Inputs that the door check leaves to the end of the transaction: a refusal with a gap

None.

## Inputs that the door check leaves to the end of the transaction: a value check that the door could make

For each case below, no refusal of the act reads the values that the refused configuration reads, and the refused configuration depends only on fields of the act and on literals. The door could decide the answer from the input alone, so the input travels through the rules and is refused when the transaction ends. The author may want a refusal at the door, which gives a clean answer instead of a rollback. These cases are not errors.

- **RecordProduct**, through the creation of a Product record from { vendor: vendor, name: name, price: price, cost: cost }, against 2: never (Product where price < cost).
  An input that sets off the rule and leaves a state that the constraint refuses is refused when the transaction ends, by the constraint. Some other firing of the rule succeeds.

  The refused inputs are the inputs for which all of the following hold: the rule is set off, and the state after the write is refused. No refusal of the act reads these values.

  ```
  this.price < this.cost
  ```

  An example of such an input (the state before the write, with the act and the records that the rule reads):

  ```
  #0 ListProduct (this): name="text 1", price=0, cost=1, actor=#2, vendor=#1
  #1 Vendor (this.vendor): name="text 2"
  #2 Staff (this.actor): name="text 3", email="text 4", identityId="text 5", role="admin"
  ```

  Checked by the evaluator: the example meets every prohibition and every proven bound that the question used as a fact, and the trigger of the rule, and after the writes of the rule are applied, the refused state holds, and the example meets the condition printed above.

  Confirmed by the concrete run: the transaction settles with the constraint broken.

  An example of an input that sets off the rule and is not refused at the end (the state before the write, with the act and the records that the rule reads):

  ```
  #0 ListProduct (this): name="text 1", price=0, cost=0, actor=#2, vendor=#1
  #1 Vendor (this.vendor): name="text 2"
  #2 Staff (this.actor): name="text 3", email="text 4", identityId="text 5", role="admin"
  ```

  Checked by the evaluator: the example meets every prohibition and every proven bound that the question used as a fact, and the trigger of the rule, and after the writes of the rule are applied, the state is not refused.

  Confirmed by the concrete run: the transaction settles without breaking the constraint anew.

## Inputs refused when the transaction ends because of the books

Each input described below is refused when the transaction ends, by the named constraint, instead of at the door. The refusal depends on the books (a key, a count, a held reference, a field of another record, or the clock), so the door cannot decide the answer from the input alone. Other inputs that set off the same rule succeed, unless the text says that the tableau could not tell. These cases are not errors.

- **ApplyPrice**, through the assignment product.price = price, against 2: never (Product where price < cost).
  An input that sets off the rule and leaves a state that the constraint refuses is refused when the transaction ends, by the constraint. Some other firing of the rule succeeds.

  An example of such an input (the state before the write, with the act and the records that the rule reads):

  ```
  #0 ChangePrice (this): price=-1, actor=#2, product=#1
  #1 Product (this.product): name="text 1", price=0, cost=0, vendor=#4
  #2 Staff (this.actor): name="text 2", email="text 3", identityId="text 4", role="staff"
  #3 VendorAssignment (a VendorAssignment of this.actor): staff=#2, vendor=#4
  #4 Vendor (a VendorAssignment of this.actor.vendor): name="text 5"
  ```

  Checked by the evaluator: the example meets every prohibition and every proven bound that the question used as a fact, and the trigger of the rule, and after the writes of the rule are applied, the refused state holds.

  Confirmed by the concrete run: the transaction settles with the constraint broken.

  An example of an input that sets off the rule and is not refused at the end (the state before the write, with the act and the records that the rule reads):

  ```
  #0 ChangePrice (this): price=0, actor=#2, product=#1
  #1 Product (this.product): name="text 1", price=0, cost=0, vendor=#4
  #2 Staff (this.actor): name="text 2", email="text 3", identityId="text 4", role="staff"
  #3 VendorAssignment (a VendorAssignment of this.actor): staff=#2, vendor=#4
  #4 Vendor (a VendorAssignment of this.actor.vendor): name="text 5"
  ```

  Checked by the evaluator: the example meets every prohibition and every proven bound that the question used as a fact, and the trigger of the rule, and after the writes of the rule are applied, the state is not refused.

  Confirmed by the concrete run: the transaction settles without breaking the constraint anew.

## Could not tell

None.

## Rules that can never fire

None.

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
