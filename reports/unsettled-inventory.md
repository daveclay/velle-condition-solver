# What blocks the pairs that are still not settled

Each of the 16 refinement pairs that the map leaves "not settled" under the setting `all` was examined again. Every open question of the pair (together, A outside B, B outside A, outside both) was asked, and each condition that the tableau did not reason about exactly was sorted into one category. A pair can be blocked by more than one category, so the counts in a row can add up to more than the number of pairs.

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
| enrollment | 4 | 0 | 0 | 0 | 0 | 0 | 4 | 0 | 0 | 0 | 0 | 0 | 4 |
| loyalty | 1 | 0 | 0 | 1 | 0 | 0 | 0 | 0 | 0 | 1 | 0 | 0 | 0 |
| membership | 5 | 0 | 0 | 5 | 0 | 0 | 0 | 0 | 0 | 5 | 0 | 0 | 0 |
| orders | 1 | 0 | 0 | 0 | 0 | 0 | 1 | 0 | 0 | 0 | 0 | 0 | 1 |
| pharmacy | 5 | 1 | 4 | 1 | 0 | 0 | 2 | 1 | 1 | 0 | 0 | 0 | 0 |
| total | 16 | 1 | 4 | 7 | 0 | 0 | 7 | 1 | 1 | 6 | 0 | 0 | 5 |

## Kinds of condition inside each category

Each number counts the pairs that have at least one open question blocked by a condition of that kind.

| category | kind of condition | pairs |
|---|---|---|
| a | a count or sum next to another collection of the same records | 1 |
| b | a count | 4 |
| b | a sum | 1 |
| c | equality of records or texts | 7 |
| f | a refinement whose definition the resolver could not read | 4 |
| f | a derived value that cannot be read (a conditional value), compared with now or today | 2 |
| f | a time of day compared with a text literal | 1 |
| f | a negated comparison on a value that may be absent | 1 |
| f | presence of a value that is not a stored field | 1 |

## Two examples per category

### a: two collections over the same records, related by filtering

- Spec `pharmacy`, base shape `Prescription`, pair `Exhausted` and `FilledPrescription`.
  - shape Exhausted = Prescription where refillsRemaining <= 0
  - shape FilledPrescription = Prescription where fills is not empty { frozen }
  - Open question "Exhausted outside FilledPrescription" is blocked by: this.refillsRemaining (= ((this.refillsAuthorized + 1) - count(#1 Fill related to this by Fill.prescription where #1 is ConsumingFill (which means: (not #1 is RejectedFill (which means: at least 1 of #2 Verification related to #1 by Verification.fill where #2.outcome == "rejected") and at most 0 of #3 ReturnToStock related to #1 by ReturnToStock.fill))))) <= 0

### b: a count or a sum that needs a witness to be shown possible

- Spec `pharmacy`, base shape `Fill`, pair `Uncollected` and `InsuredFill`.
  - shape Uncollected = ReadyForPickup where readyOn < (today - 10 days)
  - shape InsuredFill = VerifiedFill where plan is some { insurer: one InsurancePlan = plan }
  - Open question "Uncollected and InsuredFill together" is blocked by: this.fillNumber == count(#1 Fill related to this.prescription by Fill.prescription where #1.fillNumber <= this.fillNumber)
  - Open question "Uncollected outside InsuredFill" is blocked by: this.fillNumber == count(#1 Fill related to this.prescription by Fill.prescription where #1.fillNumber <= this.fillNumber)
- Spec `pharmacy`, base shape `Prescription`, pair `Exhausted` and `Cleared`.
  - shape Exhausted = Prescription where refillsRemaining <= 0
  - shape Cleared = Prescription where ((this is not AllergyConflict) and (this is not InteractionConflict)) or (exists ConflictOverride for this)
  - Open question "Exhausted outside Cleared" is blocked by: this.refillsRemaining (= ((this.refillsAuthorized + 1) - count(#1 Fill related to this by Fill.prescription where #1 is ConsumingFill (which means: (not #1 is RejectedFill (which means: at least 1 of #2 Verification related to #1 by Verification.fill where #2.outcome == "rejected") and at most 0 of #3 ReturnToStock related to #1 by ReturnToStock.fill))))) <= 0

### c: equality between records, or between texts

- Spec `loyalty`, base shape `Purchase`, pair `QualifiedPurchase` and `VipPurchase`.
  - shape QualifiedPurchase = Purchase where amount >= 100
  - shape VipPurchase = Purchase where member.tier == "gold"
  - Open question "QualifiedPurchase and VipPurchase together" is blocked by: not this.member.referrer == this.member
  - Open question "QualifiedPurchase outside VipPurchase" is blocked by: not this.member.referrer == this.member
- Spec `membership`, base shape `Member`, pair `Delinquent` and `MemberWithDisputedCharge`.
  - shape Delinquent = Member where balance < 0
  - shape MemberWithDisputedCharge = Member where exists (tickets as tix, charges as ch where tix.subject == ch.reference)
  - Open question "Delinquent and MemberWithDisputedCharge together" is blocked by: (a Ticket of this).subject == (a Charge of this).reference
  - Open question "MemberWithDisputedCharge outside Delinquent" is blocked by: (a Ticket of this).subject == (a Charge of this).reference

### d: a product, a division, or a remainder

No pair is blocked by this category.


### e: a comparison with `now` or `today` that the reasoning cannot read

No pair is blocked by this category.


### f: something else

- Spec `enrollment`, base shape `Student`, pair `Overloaded` and `Untagged`.
  - shape Overloaded = Student where count(courses) > 2
  - shape Untagged = Student where tags is empty
  - Open question "Overloaded and Untagged together" is blocked by: this is Untagged (the definition of Untagged could not be read: 'tags' is a collection of values, not of records)
  - Open question "Overloaded outside Untagged" is blocked by: not this is Untagged (the definition of Untagged could not be read: 'tags' is a collection of values, not of records)
- Spec `pharmacy`, base shape `Fill`, pair `Uncollected` and `InsuredFill`.
  - shape Uncollected = ReadyForPickup where readyOn < (today - 10 days)
  - shape InsuredFill = VerifiedFill where plan is some { insurer: one InsurancePlan = plan }
  - Open question "Uncollected and InsuredFill together" is blocked by: this.readyOn (derived) < (today - 10 days); this.plan (= this.prescription.order.patient.plan) is some
  - Open question "Uncollected outside InsuredFill" is blocked by: this.readyOn (derived) < (today - 10 days); not this.plan (= this.prescription.order.patient.plan) is some

## Pairs and their categories

| spec | pair | categories |
|---|---|---|
| enrollment | Overloaded / Untagged | f |
| enrollment | Overloaded / Honors | f |
| enrollment | Untagged / Honors | f |
| enrollment | ShortCourse / EarlyCourse | f |
| loyalty | QualifiedPurchase / VipPurchase | c |
| membership | ActiveMember / MemberWithDisputedCharge | c |
| membership | Delinquent / MemberWithDisputedCharge | c |
| membership | DeepDelinquent / MemberWithDisputedCharge | c |
| membership | ChronicDelinquent / MemberWithDisputedCharge | c |
| membership | MemberWithDisputedCharge / LateEscalatedMember | c |
| orders | ProductInFamily / ProductOfFamily | f |
| pharmacy | Exhausted / FilledPrescription | a |
| pharmacy | Exhausted / InteractionConflict | b, c |
| pharmacy | Exhausted / Cleared | b |
| pharmacy | CounsellingDue / Uncollected | b, f |
| pharmacy | Uncollected / InsuredFill | b, f |

