# What blocks the pairs that are still not settled

Each of the 82 refinement pairs that the map leaves "not settled" under the setting `all` was examined again. Every open question of the pair (together, A outside B, B outside A, outside both) was asked, and each condition that the tableau did not reason about exactly was sorted into one category. A pair can be blocked by more than one category, so the counts in a row can add up to more than the number of pairs.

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
| enrollment | 1 | 0 | 0 | 0 | 0 | 0 | 1 | 0 | 0 | 0 | 0 | 0 | 1 |
| loyalty | 1 | 0 | 0 | 1 | 0 | 0 | 0 | 0 | 0 | 1 | 0 | 0 | 0 |
| payments | 30 | 12 | 4 | 0 | 0 | 0 | 22 | 4 | 4 | 0 | 0 | 0 | 14 |
| peptides | 16 | 0 | 10 | 4 | 0 | 0 | 14 | 0 | 2 | 0 | 0 | 0 | 4 |
| pharmacy | 34 | 7 | 21 | 11 | 0 | 0 | 22 | 3 | 4 | 2 | 0 | 0 | 3 |
| total | 82 | 19 | 35 | 16 | 0 | 0 | 59 | 7 | 10 | 3 | 0 | 0 | 22 |

## Kinds of condition inside each category

Each number counts the pairs that have at least one open question blocked by a condition of that kind.

| category | kind of condition | pairs |
|---|---|---|
| a | a count or sum next to another collection of the same records | 19 |
| b | a count | 31 |
| b | a sum | 5 |
| c | equality of records or texts | 16 |
| f | a time of day compared with a text literal | 23 |
| f | a derived value that cannot be read (a conditional value), compared with now or today | 22 |
| f | a derived value that cannot be read (for example a conditional value) | 14 |
| f | a negated comparison on a value that may be absent | 1 |
| f | presence of a value that is not a stored field | 1 |

## Two examples per category

### a: two collections over the same records, related by filtering

- Spec `payments`, base shape `Order`, pair `NeverCharged` and `UnpaidOrder`.
  - shape NeverCharged = Order where chargeAttempts is empty
  - shape UnpaidOrder = Order where netPaid < amount
  - Open question "UnpaidOrder outside NeverCharged" is blocked by: this.netPaid (= (sum(#1 ChargeAttempt related to this by ChargeAttempt.order where #1 is SuccessfulCharge (which means: (#1 is CompletedAttempt (which means: at least 1 of #2 ChargeResponse related to #1 by ChargeResponse.attempt) and #1.outcome (derived) == "approved")), amount) - sum(#3 Refund related to this by Refund.order, amount))) < this.amount
  - Open question "outside both" is blocked by: this.netPaid (= (sum(#1 ChargeAttempt related to this by ChargeAttempt.order where #1 is SuccessfulCharge (which means: (#1 is CompletedAttempt (which means: at least 1 of #2 ChargeResponse related to #1 by ChargeResponse.attempt) and #1.outcome (derived) == "approved")), amount) - sum(#3 Refund related to this by Refund.order, amount))) >= this.amount
- Spec `pharmacy`, base shape `Prescription`, pair `FilledPrescription` and `Fillable`.
  - shape FilledPrescription = Prescription where fills is not empty { frozen }
  - shape Fillable = ActivePrescription and Cleared
  - Open question "FilledPrescription and Fillable together" is blocked by: (a Fill of this).fillNumber == count(#1 Fill related to this by Fill.prescription where #1.fillNumber <= (a Fill of this).fillNumber); this.refillsRemaining (= ((this.refillsAuthorized + 1) - count(#1 Fill related to this by Fill.prescription where #1 is ConsumingFill (which means: (not #1 is RejectedFill (which means: at least 1 of #2 Verification related to #1 by Verification.fill where #2.outcome == "rejected") and at most 0 of #3 ReturnToStock related to #1 by ReturnToStock.fill))))) > 0
  - Open question "Fillable outside FilledPrescription" is blocked by: this.refillsRemaining (= ((this.refillsAuthorized + 1) - count(#1 Fill related to this by Fill.prescription where #1 is ConsumingFill (which means: (not #1 is RejectedFill (which means: at least 1 of #2 Verification related to #1 by Verification.fill where #2.outcome == "rejected") and at most 0 of #3 ReturnToStock related to #1 by ReturnToStock.fill))))) > 0

### b: a count or a sum that needs a witness to be shown possible

- Spec `pharmacy`, base shape `Prescription`, pair `Expired` and `Exhausted`.
  - shape Expired = Prescription where expiresOn < today
  - shape Exhausted = Prescription where refillsRemaining <= 0
  - Open question "Expired and Exhausted together" is blocked by: this.refillsRemaining (= ((this.refillsAuthorized + 1) - count(#1 Fill related to this by Fill.prescription where #1 is ConsumingFill (which means: (not #1 is RejectedFill (which means: at least 1 of #2 Verification related to #1 by Verification.fill where #2.outcome == "rejected") and at most 0 of #3 ReturnToStock related to #1 by ReturnToStock.fill))))) <= 0
  - Open question "Expired outside Exhausted" is blocked by: this.refillsRemaining (= ((this.refillsAuthorized + 1) - count(#1 Fill related to this by Fill.prescription where #1 is ConsumingFill (which means: (not #1 is RejectedFill (which means: at least 1 of #2 Verification related to #1 by Verification.fill where #2.outcome == "rejected") and at most 0 of #3 ReturnToStock related to #1 by ReturnToStock.fill))))) > 0
- Spec `peptides`, base shape `GreenhouseTrial`, pair `EffectiveTrial` and `EvaluatedTrial`.
  - shape EffectiveTrial = CompleteTrial where efficacy >= protocol.efficacyThreshold
  - shape EvaluatedTrial = GreenhouseTrial where exists GreenhouseResult for this
  - Open question "EffectiveTrial and EvaluatedTrial together" is blocked by: count(#1 GreenhousePlot held by this in GreenhouseTrial.treatedPlots) >= this.protocol.plotsPerArm; count(#1 GreenhousePlot held by this in GreenhouseTrial.controlPlots) >= this.protocol.plotsPerArm
  - Open question "EffectiveTrial outside EvaluatedTrial" is blocked by: count(#1 GreenhousePlot held by this in GreenhouseTrial.treatedPlots) >= this.protocol.plotsPerArm; count(#1 GreenhousePlot held by this in GreenhouseTrial.controlPlots) >= this.protocol.plotsPerArm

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
| enrollment | ShortCourse / EarlyCourse | f |
| loyalty | QualifiedPurchase / VipPurchase | c |
| payments | SettledOrder / NeverCharged | a |
| payments | SettledOrder / RetryableOrder | a, f |
| payments | SettledOrder / ExhaustedOrder | a, f |
| payments | SettledOrder / RefundAfterFailure | b |
| payments | NeverCharged / UnpaidOrder | a |
| payments | NeverCharged / ReadyToShip | a |
| payments | NeverCharged / OverdueOrder | a |
| payments | UnpaidOrder / RetryableOrder | a, f |
| payments | UnpaidOrder / ExhaustedOrder | a, f |
| payments | UnpaidOrder / RefundAfterFailure | b |
| payments | RefundedOrder / RetryableOrder | f |
| payments | RefundedOrder / ExhaustedOrder | f |
| payments | ChargeableOrder / RetryableOrder | f |
| payments | ChargeableOrder / ExhaustedOrder | f |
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
| payments | ReadyToShip / RefundAfterFailure | b |
| payments | RefundAfterFailure / OverdueOrder | b |
| payments | SuccessfulCharge / TimedOutAttempt | f |
| payments | FailedCharge / TimedOutAttempt | f |
| peptides | LabValidated / GreenhouseValidated | b, c, f |
| peptides | LabValidated / Deprioritized | b, f |
| peptides | LabValidated / FieldValidated | b, f |
| peptides | GreenhouseValidated / Deprioritized | b, c, f |
| peptides | GreenhouseValidated / FieldValidated | c, f |
| peptides | Deprioritized / FieldValidated | b, f |
| peptides | LaidOutTrial / CompromisedTrial | b |
| peptides | ObservedToEnd / ActiveTrial | f |
| peptides | CompleteTrial / CompromisedTrial | b |
| peptides | EffectiveTrial / EvaluatedTrial | b, f |
| peptides | EffectiveTrial / ActiveTrial | b, f |
| peptides | EffectiveTrial / CompromisedTrial | b, f |
| peptides | PermittedTrial / SuccessfulFieldTrial | c, f |
| peptides | PlantedTrial / SuccessfulFieldTrial | f |
| peptides | NeverScouted / SuccessfulFieldTrial | f |
| peptides | SuccessfulFieldTrial / HaltedTrial | f |
| pharmacy | Discontinued / Expired | c, f |
| pharmacy | Discontinued / AllergyConflict | c |
| pharmacy | Discontinued / Cleared | c |
| pharmacy | Expired / Exhausted | b, f |
| pharmacy | Expired / Current | b, f |
| pharmacy | Expired / FilledPrescription | a, f |
| pharmacy | Expired / Voided | f |
| pharmacy | Expired / AllergyConflict | f |
| pharmacy | Expired / InteractionConflict | b, c, f |
| pharmacy | Expired / Cleared | f |
| pharmacy | Exhausted / FilledPrescription | a |
| pharmacy | Exhausted / AllergyConflict | b |
| pharmacy | Exhausted / InteractionConflict | b, c |
| pharmacy | Exhausted / Cleared | b |
| pharmacy | Current / AllergyConflict | b |
| pharmacy | Current / Cleared | b |
| pharmacy | ActivePrescription / FilledPrescription | a, f |
| pharmacy | ActivePrescription / AllergyConflict | b, f |
| pharmacy | ActivePrescription / InteractionConflict | b, c, f |
| pharmacy | ActivePrescription / Cleared | b, f |
| pharmacy | FilledPrescription / AllergyConflict | a |
| pharmacy | FilledPrescription / Cleared | a |
| pharmacy | FilledPrescription / Fillable | a, f |
| pharmacy | FilledPrescription / AutoRefill | a, f |
| pharmacy | AllergyConflict / InteractionConflict | b, c |
| pharmacy | AllergyConflict / Cleared | b, c |
| pharmacy | AllergyConflict / Fillable | b, c, f |
| pharmacy | AllergyConflict / AutoRefill | b, f |
| pharmacy | InteractionConflict / Fillable | b, c, f |
| pharmacy | InteractionConflict / AutoRefill | b, c, f |
| pharmacy | Cleared / AutoRefill | b, f |
| pharmacy | Fillable / AutoRefill | b, f |
| pharmacy | CounsellingDue / Uncollected | b, f |
| pharmacy | Uncollected / InsuredFill | b, f |

