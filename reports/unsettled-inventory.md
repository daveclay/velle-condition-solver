# What blocks the pairs that are still not settled

Each of the 180 refinement pairs that the map leaves "not settled" under the setting `all` was examined again. Every open question of the pair (together, A outside B, B outside A, outside both) was asked, and each condition that the tableau did not reason about exactly was sorted into one category. A pair can be blocked by more than one category, so the counts in a row can add up to more than the number of pairs.

- a: two collections over the same records, related by filtering.
- b: a count or a sum that needs a witness to be shown possible.
- c: equality between records, or between texts.
- d: a product, a division, or a remainder.
- e: a comparison with `now` or `today` that the reasoning cannot read.
- f: something else.

The column "only" counts the pairs for which the category is the only blocker, which are the pairs that a step on that category alone could settle, as far as the open questions go.

## Counts per spec

| spec | not settled | a | b | c | d | e | f | only a | only b | only c | only d | only e | only f |
|---|---|---|---|---|---|---|---|---|---|---|---|---|---|
| batches | 6 | 0 | 6 | 0 | 0 | 0 | 0 | 0 | 6 | 0 | 0 | 0 | 0 |
| billing | 5 | 0 | 5 | 0 | 0 | 0 | 0 | 0 | 5 | 0 | 0 | 0 | 0 |
| 00-billing | 5 | 0 | 5 | 0 | 0 | 0 | 0 | 0 | 5 | 0 | 0 | 0 | 0 |
| 01-tidy | 5 | 0 | 5 | 0 | 0 | 0 | 0 | 0 | 5 | 0 | 0 | 0 | 0 |
| 02-discounts | 5 | 0 | 5 | 0 | 0 | 0 | 0 | 0 | 5 | 0 | 0 | 0 | 0 |
| 03-remind-issued | 4 | 0 | 4 | 0 | 0 | 0 | 0 | 0 | 4 | 0 | 0 | 0 | 0 |
| 04-nudge | 4 | 0 | 4 | 0 | 0 | 0 | 0 | 0 | 4 | 0 | 0 | 0 | 0 |
| 05-zero-total-receipts | 4 | 0 | 4 | 0 | 0 | 0 | 0 | 0 | 4 | 0 | 0 | 0 | 0 |
| 06-payments-positive | 4 | 0 | 4 | 0 | 0 | 0 | 0 | 0 | 4 | 0 | 0 | 0 | 0 |
| enrollment | 1 | 0 | 0 | 0 | 0 | 0 | 1 | 0 | 0 | 0 | 0 | 0 | 1 |
| gallery | 1 | 0 | 0 | 1 | 0 | 0 | 0 | 0 | 0 | 1 | 0 | 0 | 0 |
| loyalty | 1 | 0 | 0 | 1 | 0 | 0 | 0 | 0 | 0 | 1 | 0 | 0 | 0 |
| payments | 52 | 12 | 22 | 0 | 0 | 0 | 26 | 4 | 22 | 0 | 0 | 0 | 18 |
| peptides | 26 | 0 | 16 | 8 | 0 | 0 | 14 | 0 | 8 | 4 | 0 | 0 | 4 |
| pharmacy | 57 | 11 | 40 | 19 | 0 | 0 | 25 | 5 | 14 | 3 | 0 | 0 | 3 |
| total | 180 | 23 | 120 | 29 | 0 | 0 | 66 | 9 | 86 | 9 | 0 | 0 | 26 |

## Kinds of condition inside each category

Each number counts the pairs that have at least one open question blocked by a condition of that kind.

| category | kind of condition | pairs |
|---|---|---|
| a | a count or sum next to another collection of the same records | 23 |
| b | a sum | 74 |
| b | a count | 50 |
| c | equality of records or texts | 29 |
| f | a time of day compared with a text literal | 27 |
| f | a derived value that cannot be read (a conditional value), compared with now or today | 22 |
| f | a derived value that cannot be read (for example a conditional value) | 14 |
| f | presence of a value that is not a stored field | 4 |
| f | a negated comparison on a value that may be absent | 1 |

## Two examples per category

### a: two collections over the same records, related by filtering

- Spec `payments`, base shape `Order`, pair `NeverCharged` and `UnpaidOrder`.
  - shape NeverCharged = Order where chargeAttempts is empty
  - shape UnpaidOrder = Order where netPaid < amount
  - Open question "NeverCharged and UnpaidOrder together" is blocked by: this.netPaid (= (sum(#1 ChargeAttempt related to this by ChargeAttempt.order where #1 is SuccessfulCharge (which means: (#1 is CompletedAttempt (which means: at least 1 of #2 ChargeResponse related to #1 by ChargeResponse.attempt) and #1.outcome (derived) == "approved")), amount) - sum(#3 Refund related to this by Refund.order, amount))) < this.amount
  - Open question "NeverCharged outside UnpaidOrder" is blocked by: this.netPaid (= (sum(#1 ChargeAttempt related to this by ChargeAttempt.order where #1 is SuccessfulCharge (which means: (#1 is CompletedAttempt (which means: at least 1 of #2 ChargeResponse related to #1 by ChargeResponse.attempt) and #1.outcome (derived) == "approved")), amount) - sum(#3 Refund related to this by Refund.order, amount))) >= this.amount
- Spec `pharmacy`, base shape `Prescription`, pair `FilledPrescription` and `Fillable`.
  - shape FilledPrescription = Prescription where fills is not empty { frozen }
  - shape Fillable = ActivePrescription and Cleared
  - Open question "FilledPrescription and Fillable together" is blocked by: (a Fill of this).fillNumber == count(#1 Fill related to this by Fill.prescription where #1.fillNumber <= (a Fill of this).fillNumber); this.refillsRemaining (= ((this.refillsAuthorized + 1) - count(#1 Fill related to this by Fill.prescription where #1 is ConsumingFill (which means: (not #1 is RejectedFill (which means: at least 1 of #2 Verification related to #1 by Verification.fill where #2.outcome == "rejected") and at most 0 of #3 ReturnToStock related to #1 by ReturnToStock.fill))))) > 0
  - Open question "FilledPrescription outside Fillable" is blocked by: (a Fill of this).fillNumber == count(#1 Fill related to this by Fill.prescription where #1.fillNumber <= (a Fill of this).fillNumber); this.refillsRemaining (= ((this.refillsAuthorized + 1) - count(#1 Fill related to this by Fill.prescription where #1 is ConsumingFill (which means: (not #1 is RejectedFill (which means: at least 1 of #2 Verification related to #1 by Verification.fill where #2.outcome == "rejected") and at most 0 of #3 ReturnToStock related to #1 by ReturnToStock.fill))))) <= 0

### b: a count or a sum that needs a witness to be shown possible

- Spec `pharmacy`, base shape `Drug`, pair `Controlled` and `LowStock`.
  - shape Controlled = Drug where schedule >= 2
  - shape LowStock = Drug where onHand < reorderPoint
  - Open question "Controlled and LowStock together" is blocked by: this.onHand (= sum(#1 StockLot related to this by StockLot.drug, onHand)) < this.reorderPoint
  - Open question "Controlled outside LowStock" is blocked by: this.onHand (= sum(#1 StockLot related to this by StockLot.drug, onHand)) >= this.reorderPoint
- Spec `payments`, base shape `Order`, pair `UnpaidOrder` and `RefundedOrder`.
  - shape UnpaidOrder = Order where netPaid < amount
  - shape RefundedOrder = Order where refunds is not empty
  - Open question "UnpaidOrder and RefundedOrder together" is blocked by: this.netPaid (= (sum(#1 ChargeAttempt related to this by ChargeAttempt.order where #1 is SuccessfulCharge (which means: (#1 is CompletedAttempt (which means: at least 1 of #2 ChargeResponse related to #1 by ChargeResponse.attempt) and #1.outcome (derived) == "approved")), amount) - sum(#3 Refund related to this by Refund.order, amount))) < this.amount
  - Open question "UnpaidOrder outside RefundedOrder" is blocked by: this.netPaid (= (sum(#1 ChargeAttempt related to this by ChargeAttempt.order where #1 is SuccessfulCharge (which means: (#1 is CompletedAttempt (which means: at least 1 of #2 ChargeResponse related to #1 by ChargeResponse.attempt) and #1.outcome (derived) == "approved")), amount) - sum(#3 Refund related to this by Refund.order, amount))) < this.amount

### c: equality between records, or between texts

- Spec `loyalty`, base shape `Purchase`, pair `QualifiedPurchase` and `VipPurchase`.
  - shape QualifiedPurchase = Purchase where amount >= 100
  - shape VipPurchase = Purchase where member.tier == "gold"
  - Open question "QualifiedPurchase and VipPurchase together" is blocked by: not this.member.referrer == this.member
  - Open question "QualifiedPurchase outside VipPurchase" is blocked by: not this.member.referrer == this.member
- Spec `pharmacy`, base shape `Prescription`, pair `Discontinued` and `Expired`.
  - shape Discontinued = Prescription where discontinuations is not empty
  - shape Expired = Prescription where expiresOn < today
  - Open question "Discontinued and Expired together" is blocked by: a Discontinuation of this.prescriber == this.order.prescriber
  - Open question "Discontinued outside Expired" is blocked by: a Discontinuation of this.prescriber == this.order.prescriber

### d: a product, a division, or a remainder

No pair is blocked by this category.


### e: a comparison with `now` or `today` that the reasoning cannot read

No pair is blocked by this category.


### f: something else

- Spec `enrollment`, base shape `Course`, pair `ShortCourse` and `EarlyCourse`.
  - shape ShortCourse = Course where term < 4 weeks
  - shape EarlyCourse = Course where startsAt < "09:00"
  - Open question "ShortCourse and EarlyCourse together" is blocked by: this.startsAt < "09:00"
  - Open question "ShortCourse outside EarlyCourse" is blocked by: not this.startsAt < "09:00"
- Spec `pharmacy`, base shape `Prescription`, pair `Expired` and `Voided`.
  - shape Expired = Prescription where expiresOn < today
  - shape Voided = Prescription where entryVoids is not empty
  - Open question "Expired and Voided together" is blocked by: this.expiresOn (derived) < today
  - Open question "Expired outside Voided" is blocked by: this.expiresOn (derived) < today

## Pairs and their categories

| spec | pair | categories |
|---|---|---|
| batches | Fermented / Ordered | b |
| batches | Fermented / Composite | b |
| batches | Fermented / Depleted | b |
| batches | Ordered / Composite | b |
| batches | Ordered / Depleted | b |
| batches | Composite / Depleted | b |
| billing | PaidInvoice / IssuedInvoice | b |
| billing | PaidInvoice / ArchivedInvoice | b |
| billing | OverdueInvoice / IssuedInvoice | b |
| billing | OverdueInvoice / ArchivedInvoice | b |
| billing | ActionableOverdue / IssuedInvoice | b |
| 00-billing | PaidInvoice / IssuedInvoice | b |
| 00-billing | PaidInvoice / ArchivedInvoice | b |
| 00-billing | OverdueInvoice / IssuedInvoice | b |
| 00-billing | OverdueInvoice / ArchivedInvoice | b |
| 00-billing | ActionableOverdue / IssuedInvoice | b |
| 01-tidy | PaidInvoice / IssuedInvoice | b |
| 01-tidy | PaidInvoice / ArchivedInvoice | b |
| 01-tidy | OverdueInvoice / IssuedInvoice | b |
| 01-tidy | OverdueInvoice / ArchivedInvoice | b |
| 01-tidy | ActionableOverdue / IssuedInvoice | b |
| 02-discounts | PaidInvoice / IssuedInvoice | b |
| 02-discounts | PaidInvoice / ArchivedInvoice | b |
| 02-discounts | OverdueInvoice / IssuedInvoice | b |
| 02-discounts | OverdueInvoice / ArchivedInvoice | b |
| 02-discounts | ActionableOverdue / IssuedInvoice | b |
| 03-remind-issued | PaidInvoice / IssuedInvoice | b |
| 03-remind-issued | PaidInvoice / ArchivedInvoice | b |
| 03-remind-issued | OverdueInvoice / IssuedInvoice | b |
| 03-remind-issued | OverdueInvoice / ArchivedInvoice | b |
| 04-nudge | PaidInvoice / IssuedInvoice | b |
| 04-nudge | PaidInvoice / ArchivedInvoice | b |
| 04-nudge | OverdueInvoice / IssuedInvoice | b |
| 04-nudge | OverdueInvoice / ArchivedInvoice | b |
| 05-zero-total-receipts | PaidInvoice / IssuedInvoice | b |
| 05-zero-total-receipts | PaidInvoice / ArchivedInvoice | b |
| 05-zero-total-receipts | OverdueInvoice / IssuedInvoice | b |
| 05-zero-total-receipts | OverdueInvoice / ArchivedInvoice | b |
| 06-payments-positive | PaidInvoice / IssuedInvoice | b |
| 06-payments-positive | PaidInvoice / ArchivedInvoice | b |
| 06-payments-positive | OverdueInvoice / IssuedInvoice | b |
| 06-payments-positive | OverdueInvoice / ArchivedInvoice | b |
| enrollment | ShortCourse / EarlyCourse | f |
| gallery | PostComment / PhotoComment | c |
| loyalty | QualifiedPurchase / VipPurchase | c |
| payments | SettledOrder / NeverCharged | a |
| payments | SettledOrder / RefundedOrder | b |
| payments | SettledOrder / ChargeableOrder | b |
| payments | SettledOrder / RetryableOrder | a, f |
| payments | SettledOrder / ExhaustedOrder | a, f |
| payments | SettledOrder / ReservedOrder | b |
| payments | SettledOrder / UnshippedOrder | b |
| payments | SettledOrder / RefundAfterFailure | b |
| payments | SettledOrder / InGracePeriod | b |
| payments | NeverCharged / UnpaidOrder | a |
| payments | NeverCharged / ReadyToShip | a |
| payments | NeverCharged / OverdueOrder | a |
| payments | UnpaidOrder / RefundedOrder | b |
| payments | UnpaidOrder / ChargeableOrder | b |
| payments | UnpaidOrder / RetryableOrder | a, f |
| payments | UnpaidOrder / ExhaustedOrder | a, f |
| payments | UnpaidOrder / ReservedOrder | b |
| payments | UnpaidOrder / UnshippedOrder | b |
| payments | UnpaidOrder / RefundAfterFailure | b |
| payments | UnpaidOrder / InGracePeriod | b |
| payments | RefundedOrder / RetryableOrder | f |
| payments | RefundedOrder / ExhaustedOrder | f |
| payments | RefundedOrder / ReadyToShip | b |
| payments | RefundedOrder / OverdueOrder | b |
| payments | ChargeableOrder / RetryableOrder | f |
| payments | ChargeableOrder / ExhaustedOrder | f |
| payments | ChargeableOrder / ReadyToShip | b |
| payments | ChargeableOrder / OverdueOrder | b |
| payments | RetryableOrder / ReservedOrder | f |
| payments | RetryableOrder / UnshippedOrder | f |
| payments | RetryableOrder / ReadyToShip | a, f |
| payments | RetryableOrder / RefundAfterFailure | f |
| payments | RetryableOrder / OverdueOrder | a, f |
| payments | RetryableOrder / InGracePeriod | f |
| payments | ExhaustedOrder / ReservedOrder | f |
| payments | ExhaustedOrder / UnshippedOrder | f |
| payments | ExhaustedOrder / ReadyToShip | a, f |
| payments | ExhaustedOrder / RefundAfterFailure | f |
| payments | ExhaustedOrder / OverdueOrder | a, f |
| payments | ExhaustedOrder / InGracePeriod | f |
| payments | ReservedOrder / OverdueOrder | b |
| payments | UnshippedOrder / OverdueOrder | b |
| payments | ReadyToShip / RefundAfterFailure | b |
| payments | ReadyToShip / InGracePeriod | b |
| payments | RefundAfterFailure / OverdueOrder | b |
| payments | OverdueOrder / InGracePeriod | b |
| payments | PendingAttempt / SuccessfulCharge | f |
| payments | PendingAttempt / FailedCharge | f |
| payments | SuccessfulCharge / TimedOutAttempt | f |
| payments | SuccessfulCharge / StalePendingAttempt | f |
| payments | FailedCharge / TimedOutAttempt | f |
| payments | FailedCharge / StalePendingAttempt | f |
| peptides | LabValidated / GreenhouseValidated | b, c, f |
| peptides | LabValidated / Deprioritized | b, f |
| peptides | LabValidated / FieldValidated | b, f |
| peptides | GreenhouseValidated / Deprioritized | b, c, f |
| peptides | GreenhouseValidated / FieldValidated | c, f |
| peptides | Deprioritized / FieldValidated | b, f |
| peptides | TreatedTrial / LaidOutTrial | b |
| peptides | LaidOutTrial / ObservedToEnd | b |
| peptides | LaidOutTrial / EvaluatedTrial | b |
| peptides | LaidOutTrial / ActiveTrial | b |
| peptides | LaidOutTrial / CompromisedTrial | b |
| peptides | ObservedToEnd / ActiveTrial | f |
| peptides | CompleteTrial / EvaluatedTrial | b |
| peptides | CompleteTrial / ActiveTrial | b |
| peptides | CompleteTrial / CompromisedTrial | b |
| peptides | EffectiveTrial / EvaluatedTrial | b, f |
| peptides | EffectiveTrial / ActiveTrial | b, f |
| peptides | EffectiveTrial / CompromisedTrial | b, f |
| peptides | PermittedTrial / PlantedTrial | c |
| peptides | PermittedTrial / NeverScouted | c |
| peptides | PermittedTrial / HarvestedTrial | c |
| peptides | PermittedTrial / SuccessfulFieldTrial | c, f |
| peptides | PermittedTrial / HaltedTrial | c |
| peptides | PlantedTrial / SuccessfulFieldTrial | f |
| peptides | NeverScouted / SuccessfulFieldTrial | f |
| peptides | SuccessfulFieldTrial / HaltedTrial | f |
| pharmacy | Controlled / LowStock | b |
| pharmacy | ScheduleTwo / LowStock | b |
| pharmacy | ExpiredLot / QuarantinedLot | b |
| pharmacy | ExpiredLot / RecalledLot | b |
| pharmacy | QuarantinedLot / RecalledLot | b |
| pharmacy | RecalledLot / UsableLot | b |
| pharmacy | Discontinued / Expired | c, f |
| pharmacy | Discontinued / Exhausted | b, c |
| pharmacy | Discontinued / FilledPrescription | a, c |
| pharmacy | Discontinued / Voided | c |
| pharmacy | Discontinued / AllergyConflict | c |
| pharmacy | Discontinued / InteractionConflict | b, c |
| pharmacy | Discontinued / Cleared | c |
| pharmacy | Expired / Exhausted | b, f |
| pharmacy | Expired / Current | b, f |
| pharmacy | Expired / FilledPrescription | a, f |
| pharmacy | Expired / Voided | f |
| pharmacy | Expired / AllergyConflict | f |
| pharmacy | Expired / InteractionConflict | b, c, f |
| pharmacy | Expired / Cleared | f |
| pharmacy | Exhausted / FilledPrescription | a |
| pharmacy | Exhausted / Voided | b |
| pharmacy | Exhausted / AllergyConflict | b |
| pharmacy | Exhausted / InteractionConflict | b, c |
| pharmacy | Exhausted / Cleared | b |
| pharmacy | Current / FilledPrescription | a |
| pharmacy | Current / AllergyConflict | b |
| pharmacy | Current / InteractionConflict | b, c |
| pharmacy | Current / Cleared | b |
| pharmacy | ActivePrescription / FilledPrescription | a, f |
| pharmacy | ActivePrescription / AllergyConflict | b, f |
| pharmacy | ActivePrescription / InteractionConflict | b, c, f |
| pharmacy | ActivePrescription / Cleared | b, f |
| pharmacy | FilledPrescription / Voided | a |
| pharmacy | FilledPrescription / AllergyConflict | a |
| pharmacy | FilledPrescription / InteractionConflict | a, b, c |
| pharmacy | FilledPrescription / Cleared | a |
| pharmacy | FilledPrescription / Fillable | a, f |
| pharmacy | FilledPrescription / AutoRefill | a, f |
| pharmacy | Voided / InteractionConflict | b, c |
| pharmacy | AllergyConflict / InteractionConflict | b, c |
| pharmacy | AllergyConflict / Cleared | b, c |
| pharmacy | AllergyConflict / Fillable | b, c, f |
| pharmacy | AllergyConflict / AutoRefill | b, f |
| pharmacy | InteractionConflict / Cleared | b, c |
| pharmacy | InteractionConflict / Fillable | b, c, f |
| pharmacy | InteractionConflict / AutoRefill | b, c, f |
| pharmacy | Cleared / AutoRefill | b, f |
| pharmacy | Fillable / AutoRefill | b, f |
| pharmacy | VerifiedFill / ConsumingFill | b |
| pharmacy | ConsumingFill / CounsellingDue | b |
| pharmacy | ConsumingFill / InsuredFill | b, f |
| pharmacy | CounsellingDue / ReadyForPickup | b |
| pharmacy | CounsellingDue / Uncollected | b, f |
| pharmacy | CounsellingDue / InsuredFill | b, f |
| pharmacy | ReadyForPickup / InsuredFill | b, f |
| pharmacy | Uncollected / InsuredFill | b, f |

