# Prohibitions: pharmacy

The refinement map of the spec was built three times: with prohibitions off, with the prohibitions that read only the fields of their own record (own), and with every prohibition (all). A prohibition is a background fact about every record of its shape: the forbidden configuration does not hold for the record.

## Summary

| | off | own | all |
|---|---|---|---|
| empty refinements | 0 | 0 | 0 |
| base shapes with no record | 0 | 0 | 0 |
| prohibitions not used | 0 | 30 | 0 |
| questions | 533 | 594 | 594 |
| questions that hit the node limit | 0 | 0 | 0 |
| questions the tableau could not tell | 0 | 0 | 0 |
| time in ms | 71 | 187 | 797 |

Of the pairs that change, 7 gain a proof and 11 lose certainty: a pair "loses certainty" when a prohibition adds a fact that the tableau does not reason about exactly, so that an answer that was shown possible is now only "no clash found".

Pairs that change classification: 2 pairs between off and own, 21 pairs between own and all, 21 pairs between off and all.

## Empty refinements and base shapes

No refinement or base shape is empty under any setting.

## Pairs whose classification changes

| base | A | B | off | own | all | effect | prohibitions | what changed |
|---|---|---|---|---|---|---|---|---|
| Staff | Pharmacist | LicensedPharmacist | B is always an A, strictly | B is always an A, strictly | B is always an A, possibly the same records | certainty lost |  | all: Pharmacist and LicensedPharmacist together, now not settled: no clash found, but the tableau did not reason about: this.email == this.email; (a LicenceRenewal of this.actor).email != this.email; this.identityId == this.identityId; (a LicenceRenewal of this.actor).identityId != this.identityId; this.email == (a LicenceRenewal of th...<br>all: Pharmacist outside LicensedPharmacist, now not settled: no clash found, but the tableau did not reason about: this.email == this.email; this.identityId == this.identityId<br>all: outside both, now not settled: no clash found, but the tableau did not reason about: this.email == this.email; this.identityId == this.identityId |
| Staff | Pharmacist | LicenceExpiringSoon | B is always an A, strictly | B is always an A, strictly | B is always an A, possibly the same records | certainty lost |  | all: Pharmacist and LicenceExpiringSoon together, now not settled: no clash found, but the tableau did not reason about: this.email == this.email; (a LicenceRenewal of this.actor).email != this.email; this.identityId == this.identityId; (a LicenceRenewal of this.actor).identityId != this.identityId; this.email == (a LicenceRenewal of th...<br>all: Pharmacist outside LicenceExpiringSoon, now not settled: no clash found, but the tableau did not reason about: this.email == this.email; this.identityId == this.identityId<br>all: outside both, now not settled: no clash found, but the tableau did not reason about: this.email == this.email; this.identityId == this.identityId |
| Staff | LicensedPharmacist | LicenceExpiringSoon | B is always an A, strictly | B is always an A, strictly | B is always an A, possibly the same records | certainty lost |  | all: LicensedPharmacist and LicenceExpiringSoon together, now not settled: no clash found, but the tableau did not reason about: this.email == this.email; (a LicenceRenewal of this.actor).email != this.email; this.identityId == this.identityId; (a LicenceRenewal of this.actor).identityId != this.identityId; this.email == (a LicenceRenewal of th...<br>all: LicensedPharmacist outside LicenceExpiringSoon, now not settled: no clash found, but the tableau did not reason about: this.email == this.email; (a LicenceRenewal of this.actor).email != this.email; (a second LicenceRenewal of this.actor).email != this.email; this.identityId == this.identityId; (a LicenceRenewal of this.actor).identit...<br>all: outside both, now not settled: no clash found, but the tableau did not reason about: this.email == this.email; this.identityId == this.identityId |
| Prescription | Discontinued | AllergyConflict | partly overlap | partly overlap | not settled | certainty lost |  | all: Discontinued and AllergyConflict together, now not settled: no clash found, but the tableau did not reason about: a Discontinuation of this.prescriber == this.order.prescriber<br>all: Discontinued outside AllergyConflict, now not settled: no clash found, but the tableau did not reason about: a Discontinuation of this.prescriber == this.order.prescriber |
| Prescription | Discontinued | Cleared | partly overlap | partly overlap | not settled | certainty lost |  | all: Discontinued and Cleared together, now not settled: no clash found, but the tableau did not reason about: a Discontinuation of this.prescriber == this.order.prescriber<br>all: Discontinued outside Cleared, now not settled: no clash found, but the tableau did not reason about: a Discontinuation of this.prescriber == this.order.prescriber |
| Prescription | Exhausted | FilledPrescription | partly overlap | not settled | not settled | certainty lost |  | own: Exhausted outside FilledPrescription, now not settled: no clash found, but the tableau did not reason about: this.refillsRemaining |
| Prescription | Exhausted | InteractionConflict | partly overlap | partly overlap | not settled | certainty lost |  | all: Exhausted and InteractionConflict together, now not settled: no clash found, but the tableau did not reason about: this.refillsRemaining |
| Prescription | FilledPrescription | AllergyConflict | partly overlap | partly overlap | not settled | certainty lost |  | all: FilledPrescription and AllergyConflict together, now not settled: no clash found, but the tableau did not reason about: (a Fill of this).fillNumber == count(#1 Fill related to this by Fill.prescription where #1.fillNumber <= (a Fill of this).fillNumber)<br>all: FilledPrescription outside AllergyConflict, now not settled: no clash found, but the tableau did not reason about: (a Fill of this).fillNumber == count(#1 Fill related to this by Fill.prescription where #1.fillNumber <= (a Fill of this).fillNumber) |
| Prescription | FilledPrescription | Cleared | partly overlap | partly overlap | not settled | certainty lost |  | all: FilledPrescription and Cleared together, now not settled: no clash found, but the tableau did not reason about: (a Fill of this).fillNumber == count(#1 Fill related to this by Fill.prescription where #1.fillNumber <= (a Fill of this).fillNumber)<br>all: FilledPrescription outside Cleared, now not settled: no clash found, but the tableau did not reason about: (a Fill of this).fillNumber == count(#1 Fill related to this by Fill.prescription where #1.fillNumber <= (a Fill of this).fillNumber) |
| Prescription | AllergyConflict | Cleared | partly overlap | partly overlap | not settled | certainty lost |  | all: AllergyConflict and Cleared together, now not settled: no clash found, but the tableau did not reason about: (a ConflictOverride of this.actor).email == (a ConflictOverride of this.actor).email; (a ConflictOverride of this.actor).identityId == (a ConflictOverride of this.actor).identityId |
| Prescription | Cleared | Fillable | B is always an A, possibly the same records | B is always an A, strictly | B is always an A, possibly the same records | certainty lost |  | own: Cleared outside Fillable, now shown possible: a sketch of 4 records (Prescription, PrescriberOrder, Patient, Discontinuation)<br>all: Cleared outside Fillable, now not settled: no clash found, but the tableau did not reason about: this.refillsRemaining |
| Fill | VerifiedFill | RejectedFill | partly overlap | partly overlap | never overlap | proof gained | 42 | all: VerifiedFill and RejectedFill together, now proven impossible: (a Verification of this).outcome == "approved" must hold (from part 1, through the definition of VerifiedFill), and (a Verification of this).outcome == "rejected" must hold (from part 2, through the definition of Reje... |
| Fill | VerifiedFill | InsuredFill | B is always an A, possibly the same records | B is always an A, possibly the same records | B is always an A, strictly | other |  | all: VerifiedFill and InsuredFill together, now shown possible: a checked example of 7 records (Fill, Prescription, Verification, PrescriberOrder, Patient, InsurancePlan, Drug)<br>all: VerifiedFill outside InsuredFill, now shown possible: a checked example of 6 records (Fill, Prescription, Verification, Drug, PrescriberOrder, Patient) |
| Fill | RejectedFill | CounsellingDue | partly overlap | partly overlap | never overlap | proof gained | 42 | all: RejectedFill and CounsellingDue together, now proven impossible: (a Verification of this).outcome == "rejected" must hold (from part 1, through the definition of RejectedFill), and (a Verification of this).outcome == "approved" must hold (from part 2, through the definition of Veri... |
| Fill | RejectedFill | ReadyForPickup | partly overlap | partly overlap | never overlap | proof gained | 42 | all: RejectedFill and ReadyForPickup together, now proven impossible: (a Verification of this).outcome == "rejected" must hold (from part 1, through the definition of RejectedFill), and (a Verification of this).outcome == "approved" must hold (from part 2, through the definition of Veri... |
| Fill | RejectedFill | Uncollected | not settled | not settled | never overlap | proof gained | 42 | all: RejectedFill and Uncollected together, now proven impossible: (a Verification of this).outcome == "rejected" must hold (from part 1, through the definition of RejectedFill), and (a Verification of this).outcome == "approved" must hold (from part 2, through the definition of Veri... |
| Fill | RejectedFill | InsuredFill | not settled | not settled | never overlap | proof gained | 42 | all: RejectedFill and InsuredFill together, now proven impossible: (a Verification of this).outcome == "rejected" must hold (from part 1, through the definition of RejectedFill), and (a Verification of this).outcome == "approved" must hold (from part 2, through the definition of Veri...<br>all: InsuredFill outside RejectedFill, now shown possible: a checked example of 7 records (Fill, Prescription, PrescriberOrder, Patient, InsurancePlan, Verification, Drug) |
| Fill | ConsumingFill | ReadyForPickup | partly overlap | partly overlap | B is always an A, strictly | proof gained | 42 | all: ReadyForPickup outside ConsumingFill, now proven impossible: this must have no ReturnToStock records related to it (from part 1, through the definition of ReadyForPickup), but a ReturnToStock of this is required (from part 2, through the negation of the definition of ConsumingF... |
| Fill | ConsumingFill | Uncollected | not settled | not settled | B is always an A, strictly | proof gained | 42 | all: Uncollected outside ConsumingFill, now proven impossible: this must have no ReturnToStock records related to it (from part 1, through the definition of ReadyForPickup, through the definition of Uncollected), but a ReturnToStock of this is required (from part 2, through the n... |
| Fill | ConsumingFill | InsuredFill | not settled | not settled | partly overlap | other |  | all: ConsumingFill and InsuredFill together, now shown possible: a checked example of 7 records (Fill, Prescription, PrescriberOrder, Patient, InsurancePlan, Verification, Drug)<br>all: InsuredFill outside ConsumingFill, now shown possible: a checked example of 8 records (Fill, Prescription, PrescriberOrder, Patient, InsurancePlan, Verification, Drug, ReturnToStock) |
| Fill | CounsellingDue | InsuredFill | not settled | not settled | partly overlap | other |  | all: CounsellingDue and InsuredFill together, now shown possible: a checked example of 9 records (Fill, Prescription, PrescriberOrder, Patient, InsurancePlan, Verification, Drug, StockLot, Drug)<br>all: CounsellingDue outside InsuredFill, now shown possible: a checked example of 8 records (Fill, Prescription, Verification, Drug, PrescriberOrder, Patient, StockLot, Drug)<br>all: InsuredFill outside CounsellingDue, now shown possible: a checked example of 9 records (Fill, Prescription, PrescriberOrder, Patient, InsurancePlan, Verification, Drug, Counselling, Staff) |
| Fill | ReadyForPickup | InsuredFill | not settled | not settled | partly overlap | other |  | all: ReadyForPickup and InsuredFill together, now shown possible: a checked example of 7 records (Fill, Prescription, PrescriberOrder, Patient, InsurancePlan, Verification, Drug)<br>all: ReadyForPickup outside InsuredFill, now shown possible: a checked example of 6 records (Fill, Prescription, Verification, Drug, PrescriberOrder, Patient)<br>all: InsuredFill outside ReadyForPickup, now shown possible: a checked example of 8 records (Fill, Prescription, PrescriberOrder, Patient, InsurancePlan, Verification, Drug, Pickup) |

## Prohibitions not used

Under all, the tableau cannot read:

- nothing.

Under own, the tableau also leaves out the prohibitions that read beyond their own record:

- 1: LicenceRenewal requires pharmacist to be Pharmacist. Left out because the condition reads this.pharmacist, which is another record, to test whether the record is a Pharmacist.
- 5: SetReorderPoint requires (actor to be Administrator) or (actor to be Pharmacist). Left out because the condition reads this.actor, which is another record, to test whether the record is an Administrator.
- 9: never (StockLot where onHand < 0). Left out because the condition sums a collection of Fill records.
- 10: CountLot requires (actor to be Technician) or (actor to be Pharmacist). Left out because the condition reads this.actor, which is another record, to test whether the record is a Technician.
- 15: never (Prescription where (drug is ScheduleTwo) and (refillsAuthorized > 0)). Left out because the condition reads this.drug, which is another record, to test whether the record is a ScheduleTwo.
- 16: never (Prescription where (drug is Controlled) and (refillsAuthorized > 5)). Left out because the condition reads this.drug, which is another record, to test whether the record is a Controlled.
- 17: Discontinuation requires prescriber == prescription.order.prescriber. Left out because the condition reads this.prescription.order.prescriber, a field of another record.
- 19: FillPrescription requires (filledBy to be Technician) or (filledBy to be Pharmacist). Left out because the condition reads this.filledBy, which is another record, to test whether the record is a Technician.
- 20: FillPrescription requires lot.drug == prescription.drug. Left out because the condition reads this.lot.drug, a field of another record.
- 21: never (FillPrescription where (lot is ExpiredLot) or (lot is QuarantinedLot)). Left out because the condition reads this.lot, which is another record, to test whether the record is an ExpiredLot.
- 22: never (FillPrescription where (quantity <= 0) or (quantity > prescription.quantity)). Left out because the condition reads this.prescription.quantity, a field of another record.
- 23: Fill requires fillNumber == count(prescription.fills where fillNumber <= this.fillNumber). Left out because the condition counts a collection of Fill records.
- 24: never (FillPrescription where (lot.drug is Controlled) and (not (exists (prescription.monitoringChecks where cleared and (checkedAt > (now - 24 hours)))))). Left out because the condition reads this.lot.drug, which is another record, to test whether the record is a Controlled.
- 26: never (VerifyFill where (actor == fill.filledBy) and (fill.lot.drug is Controlled)). Left out because the condition reads this.fill.filledBy, a field of another record.
- 27: PickUp requires (fill to be VerifiedFill) and (not (exists ReturnToStock for fill)). Left out because the condition reads this.fill, which is another record, to test whether the record is a VerifiedFill.
- 28: never (PickUp where fill is CounsellingDue). Left out because the condition reads this.fill, which is another record, to test whether the record is a CounsellingDue.
- 29: never (PickUp where amountPaid < fill.amountDue). Left out because the condition reads this.fill.amountDue (derived), a field of another record.
- 31: HireStaff requires actor to be Administrator. Left out because the condition reads this.actor, which is another record, to test whether the record is an Administrator.
- 32: LicenceRenewal requires actor to be Administrator. Left out because the condition reads this.actor, which is another record, to test whether the record is an Administrator.
- 33: WithdrawPriceChange requires actor to be Administrator. Left out because the condition reads this.actor, which is another record, to test whether the record is an Administrator.
- 34: VoidEntry requires actor to be Pharmacist. Left out because the condition reads this.actor, which is another record, to test whether the record is a Pharmacist.
- 35: ConflictOverride requires actor to be Pharmacist. Left out because the condition reads this.actor, which is another record, to test whether the record is a Pharmacist.
- 36: MonitoringCheck requires actor to be Pharmacist. Left out because the condition reads this.actor, which is another record, to test whether the record is a Pharmacist.
- 37: VerifyFill requires actor to be LicensedPharmacist. Left out because the condition reads this.actor, which is another record, to test whether the record is a LicensedPharmacist.
- 38: Counselling requires actor to be Pharmacist. Left out because the condition reads this.actor, which is another record, to test whether the record is a Pharmacist.
- 39: email: text unique. Left out because the condition reads a collection of Staff records.
- 40: identityId: text unique. Left out because the condition reads a collection of Staff records.
- 41: unique (drug, effectiveOn). Left out because the condition reads a collection of PriceChange records.
- 42: fill: one Fill unique. Left out because the condition reads a collection of Verification records.
- 43: fill: one Fill unique. Left out because the condition reads a collection of Pickup records.

## Prohibitions of the spec

- 1: LicenceRenewal requires pharmacist to be Pharmacist
- 2: never (Drug where ((schedule < 0) or (schedule == 1)) or (schedule > 5))
- 3: never (Interaction where drugA == drugB)
- 4: never (PriceChange where unitPrice < 0)
- 5: SetReorderPoint requires (actor to be Administrator) or (actor to be Pharmacist)
- 6: never (SetReorderPoint where reorderPoint < 0)
- 7: never (Drug where reorderPoint < 0)
- 8: never (StockLot where received <= 0)
- 9: never (StockLot where onHand < 0)
- 10: CountLot requires (actor to be Technician) or (actor to be Pharmacist)
- 11: never (CountLot where counted < 0)
- 12: never (Prescription where quantity <= 0)
- 13: never (Prescription where daysSupply <= 0)
- 14: never (Prescription where refillsAuthorized < 0)
- 15: never (Prescription where (drug is ScheduleTwo) and (refillsAuthorized > 0))
- 16: never (Prescription where (drug is Controlled) and (refillsAuthorized > 5))
- 17: Discontinuation requires prescriber == prescription.order.prescriber
- 18: never (CorrectEntry where quantity <= 0)
- 19: FillPrescription requires (filledBy to be Technician) or (filledBy to be Pharmacist)
- 20: FillPrescription requires lot.drug == prescription.drug
- 21: never (FillPrescription where (lot is ExpiredLot) or (lot is QuarantinedLot))
- 22: never (FillPrescription where (quantity <= 0) or (quantity > prescription.quantity))
- 23: Fill requires fillNumber == count(prescription.fills where fillNumber <= this.fillNumber)
- 24: never (FillPrescription where (lot.drug is Controlled) and (not (exists (prescription.monitoringChecks where cleared and (checkedAt > (now - 24 hours))))))
- 25: never (Fill where quantity <= 0)
- 26: never (VerifyFill where (actor == fill.filledBy) and (fill.lot.drug is Controlled))
- 27: PickUp requires (fill to be VerifiedFill) and (not (exists ReturnToStock for fill))
- 28: never (PickUp where fill is CounsellingDue)
- 29: never (PickUp where amountPaid < fill.amountDue)
- 30: never (Adjudication where (paidAmount < 0) or (patientPays < 0))
- 31: HireStaff requires actor to be Administrator
- 32: LicenceRenewal requires actor to be Administrator
- 33: WithdrawPriceChange requires actor to be Administrator
- 34: VoidEntry requires actor to be Pharmacist
- 35: ConflictOverride requires actor to be Pharmacist
- 36: MonitoringCheck requires actor to be Pharmacist
- 37: VerifyFill requires actor to be LicensedPharmacist
- 38: Counselling requires actor to be Pharmacist
- 39: email: text unique
- 40: identityId: text unique
- 41: unique (drug, effectiveOn)
- 42: fill: one Fill unique
- 43: fill: one Fill unique
