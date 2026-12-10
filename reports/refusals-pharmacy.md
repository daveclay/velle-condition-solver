# Refusals: pharmacy

A constraint is a `never` or a `requires` over a kept shape, and the constraint must hold in the settled state at the end of a transaction. A required reference that points at a record also holds that record in place. A rule can write a state that a constraint refuses, and Velle then rolls the whole transaction back, including the act that started the transaction, and keeps no record of the refusal. A prohibition over a transient act is different: Velle checks the prohibition once, when the act arrives, so no rule can break the prohibition. For each rule and each constraint that the rule moves, the tableau asked two questions, starting from a state that the rule can read with the trigger of the rule holding. The first question is whether the state that the rule writes can meet the forbidden configuration. When the answer is yes, the second question is whether the rule can also write a state outside the forbidden configuration. A spec is invalid only when the spec contradicts itself whatever the input, so only a rule for which the second answer is no is an error: every firing of the rule leaves a state that the constraint refuses, and the rule can never succeed. When the second answer is yes, some input is refused when the transaction ends instead of at the door. Whether that matters depends on what the author wanted, so the report only says which inputs are refused and by which constraint.

## Summary

| answer | questions |
|---|---|
| error | 0 |
| every firing rolls back unless repaired | 0 |
| inputs refused at transaction end | 3 |
| rule can never fire | 0 |
| could not tell | 4 |
| safe | 6 |

The tableau took 982 ms.

## Errors

None.

## Every firing rolls back unless repaired

None.

## Inputs refused when the transaction ends

Each input described below is refused when the transaction ends, by the named constraint, instead of at the door. Other inputs that set off the same rule succeed, unless the text says that the tableau could not tell. These cases are not errors.

- **RecordFill**, through the creation of a Fill record from { prescription: prescription, lot: lot, quantity: quantity, fillNumber: fillNumber, filledBy: filledBy, unitPrice: lot.drug.unitPrice }, against 23: Fill requires fillNumber == count(prescription.fills where fillNumber <= this.fillNumber).
  An input that sets off the rule and leaves a state that the constraint refuses is refused when the transaction ends, by the constraint. Some other firing of the rule succeeds.

  An example of such an input (the state before the write, with the act and the records that the rule reads):

  ```
  #0 FillPrescription (this): requestKey="text 1", quantity=1, fillNumber=0, filledBy=#4, prescription=#3, lot=#1
  #1 StockLot (this.lot): lotNumber="text 2", expiresOn=1970-01-01, received=1, drug=#2, purchaseOrder=none
  #2 Drug (this.lot.drug): name="text 3", strength="text 4", form="text 5", schedule=0, requiresCounselling=false, reorderPoint=0
  #3 Prescription (this.prescription): quantity=1, daysSupply=1, refillsAuthorized=0, directions="text 6", order=#5, drug=#2
  #4 Staff (this.filledBy): name="text 7", email="text 8", identityId="text 9", role="technician"
  #5 PrescriberOrder (this.prescription.order): writtenOn=1970-01-01, patient=#6
  #6 Patient (this.prescription.order.patient): name="text 10", birthDate=2024-10-04, phone="text 11", plan=none
  today = 1970-01-01
  now = 1970-01-01T12:00
  ```
- **RecordVerification**, through the creation of a Verification record from { fill: fill, pharmacist: actor, outcome: outcome, note: note }, against 42: fill: one Fill unique.
  An input that sets off the rule and leaves a state that the constraint refuses is refused when the transaction ends, by the constraint. Some other firing of the rule succeeds.

  An example of such an input (the state before the write, with the act and the records that the rule reads):

  ```
  #0 VerifyFill (this): outcome="approved", note="text 1", actor=#1, fill=#4
  #1 Staff (this.actor): name="text 2", email="text 3", identityId="text 4", role="pharmacist"
  #2 LicenceRenewal (a LicenceRenewal of this.actor): licenceNumber="text 5", expiresOn=1970-01-01, actor=#3, pharmacist=#1
  #3 Staff (a LicenceRenewal of this.actor.actor): name="text 6", email="text 7", identityId="text 8", role="admin"
  #4 Fill (this.fill): quantity=1, fillNumber=1, unitPrice=0, filledOn=2024-10-04, filledAt=2024-10-04T00:00, prescription=#5, filledBy=#3
  #5 Prescription (this.fill.prescription): quantity=1, daysSupply=1, refillsAuthorized=0, directions="text 9", drug=#7
  #6 Verification (a Verification of this.fill): outcome="approved", note="text 10", verifiedAt=2024-10-04T00:00, fill=#4
  #7 Drug (this.fill.prescription.drug): name="text 11", strength="text 12", form="text 13", schedule=0, requiresCounselling=false, reorderPoint=0
  today = 1970-01-01
  now = 1970-01-01T12:00
  ```
- **RecordPickup**, through the creation of a Pickup record from { fill: fill, collectedBy: collectedBy, amountPaid: amountPaid }, against 43: fill: one Fill unique.
  An input that sets off the rule and leaves a state that the constraint refuses is refused when the transaction ends, by the constraint. Some other firing of the rule succeeds.

  An example of such an input (the state before the write, with the act and the records that the rule reads):

  ```
  #0 PickUp (this): collectedBy="text 1", amountPaid=0, fill=#1
  #1 Fill (this.fill): quantity=1, fillNumber=1, unitPrice=0, filledOn=2024-10-04, filledAt=2024-10-04T00:00, prescription=#2
  #2 Prescription (this.fill.prescription): quantity=1, daysSupply=1, refillsAuthorized=0, directions="text 2", drug=#9
  #3 Verification (a Verification of this.fill): outcome="approved", note="text 3", verifiedAt=2024-10-04T00:00, fill=#1
  #4 Pickup (a Pickup of this.fill): collectedBy="text 4", amountPaid=0, pickedUpAt=2024-10-04T00:00, fill=#1
  #5 Claim (a Claim of this.fill): amount=0, claimKey="text 5", submittedAt=2024-10-04T00:00, fill=#1
  #6 ClaimResponse (a ClaimResponse of a Claim of this.fill): outcome="paid", paidAmount=0, patientPays=0, respondedAt=2024-10-04T00:00, claim=#5
  #7 Counselling (a Counselling of this.fill): notes="text 6", actor=#8, fill=#1
  #8 Staff (a Counselling of this.fill.actor): name="text 7", email="text 8", identityId="text 9", role="pharmacist"
  #9 Drug (this.fill.prescription.drug): name="text 10", strength="text 11", form="text 12", schedule=0, requiresCounselling=false, reorderPoint=0
  ```

## Could not tell

For each rule below, the tableau could not decide, and the reason says what stopped the tableau.

- **RecordHire**, through the creation of a Staff record from { name: name, email: email, identityId: identityId, role: role }, against 39: email: text unique.
  The tableau found no clash but could not show a state, because it does not reason exactly about this.actor.email == this.email; (a second Staff).email == this.email; (a second Staff).email != this.actor.email.
- **RecordHire**, through the creation of a Staff record from { name: name, email: email, identityId: identityId, role: role }, against 40: identityId: text unique.
  The tableau found no clash but could not show a state, because it does not reason exactly about this.actor.identityId == this.identityId; (a second Staff).identityId == this.identityId; (a second Staff).email != this.actor.email.
- **AdjustCount**, through a write of the rule, against 9: never (StockLot where onHand < 0).
  The constraint sums a collection of StockAdjustment records that the rule adds to.
- **RecordFill**, through a write of the rule, against 9: never (StockLot where onHand < 0).
  The constraint sums a collection of Fill records that the rule adds to.

## Rules that can never fire

None.

## Safe

For each pair below, the tableau showed that the written state never meets the forbidden configuration, given the state that the rule reads.

| rule | constraint | write | state read |
|---|---|---|---|
| ApplyWithdrawal | 41: unique (drug, effectiveOn) | deleting PriceChange records | all |
| ApplyReorderPoint | 7: never (Drug where reorderPoint < 0) | the assignment drug.reorderPoint = reorderPoint | all |
| ApplyCorrection | 12: never (Prescription where quantity <= 0) | the assignment prescription.quantity = quantity | all |
| RecordFill | 25: never (Fill where quantity <= 0) | the creation of a Fill record from { prescription: prescription, lot: lot, quantity: quantity, fillNumber: fillNumber, filledBy: filledBy, unitPrice: lot.drug.unitPrice } | all |
| RecordVerification | 9: never (StockLot where onHand < 0) | the creation of a Verification record from { fill: fill, pharmacist: actor, outcome: outcome, note: note } | all |
| ReturnUncollected | 9: never (StockLot where onHand < 0) | the creation of a ReturnToStock record from { fill: this, returnedOn: today } | all |

## Advisory: constraints that the rules already guarantee

Each constraint below holds in every settled state because of the rules alone. Every rule that creates a record of the constrained shape gives the new record values outside the forbidden configuration, and every other write that can move the constraint keeps the record outside the forbidden configuration. The proof never used the constraint itself as a fact about the state after a write. A redundant constraint is not an error. The constraint still keeps the promise if a later change to the rules breaks the guarantee, and the constraint tells a reader of the spec what the author intends. The proof may rest on a refusal at the door, as on every other prohibition that holds before the write, so a constraint and the refusal that the constraint rests on should not both be removed.

- **25: never (Fill where quantity <= 0)**
  Records are created by RecordFill.
  - RecordFill, through the creation of a Fill record from { prescription: prescription, lot: lot, quantity: quantity, fillNumber: fillNumber, filledBy: filledBy, unitPrice: lot.drug.unitPrice }: The written state never meets the forbidden configuration.

## Advisory: refusals that duplicate a constraint

Each refusal below turns away only acts that would end in a refused state anyway. For each act that breaks the refusal, the named rule runs when the act arrives, the rule writes a state that the named constraint refuses, and no rule repairs the state, so the transaction would roll back. Keeping the refusal can still be good style, because a refusal at the door gives a clean answer instead of a rollback. The refusal may be the very guard that a guaranteed constraint above rests on, so the refusal and that constraint should not both be removed.

- **6: never (SetReorderPoint where reorderPoint < 0)** over the act SetReorderPoint: the rule ApplyReorderPoint, through the assignment drug.reorderPoint = reorderPoint, breaks the constraint 7: never (Drug where reorderPoint < 0).

## Advisories that the tableau could not decide

No advisory is reported for the cases below, because the tableau could not tell.

- 39: email: text unique: The tableau could not decide for every rule that writes records of Staff. RecordHire: The tableau found no clash but could not show a state, because it does not reason exactly about this.actor.email == this.email; (a second Staff).email == this.email; (a second Staff).email != this.actor.email.
- 40: identityId: text unique: The tableau could not decide for every rule that writes records of Staff. RecordHire: The tableau found no clash but could not show a state, because it does not reason exactly about this.actor.identityId == this.identityId; (a second Staff).identityId == this.identityId; (a second Staff).email != this.actor.email.
- 11: never (CountLot where counted < 0), rule AdjustCount, 9: never (StockLot where onHand < 0): The constraint sums a collection of StockAdjustment records that the rule adds to.
- 31: HireStaff requires actor to be Administrator, rule RecordHire, 39: email: text unique: The tableau found no clash while it checked that the written state breaks the constraint, and could not show a state.
- 31: HireStaff requires actor to be Administrator, rule RecordHire, 40: identityId: text unique: The tableau found no clash while it checked that the written state breaks the constraint, and could not show a state.

## Constraints that the tableau cannot read

None.
