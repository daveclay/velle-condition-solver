# Witness measurement

This note measures what would happen if an error needed a witness. A witness is a sequence of transactions, starting from empty books, that concrete runs show reaching a state from which the start of the finding ends forbidden. Nothing about the findings changed: no kind, no report, and no existing test expectation. The measurement came from the new command `./gradlew run --args="--refusals --witness [path]"`, with the limits `--witness-seconds` (default 10) and `--witness-steps` (default 8). The sweep ran on 2026-12-12.

## Method

The search lives in `src/main/kotlin/conditionsolver/tableau/WitnessSearch.kt`. A step is an act that arrives (with its fields and the parts that arrive with the act), a tick of a schedule (every rule on the schedule fires for every current member of its condition, each firing as its own transaction, and the clock may move forward first), or a seed of a record of a shape that no act, no part, and no rule creates. An act that a prohibition over requests refuses is turned away at the door and changes nothing, and the search checks that with the independent `Evaluator`, because `TransactionRun` does not. A seed is allowed only when the settled books break no constraint. A transaction that settles with a broken constraint is rolled back and changes nothing. A firing behind `after commit` runs as its own transaction on the saved state, after the condition of the firing is read again. A transaction that `TransactionRun` cannot run, or cuts short, ends that branch as unknown, and the search counts the reasons. The search is best-first: the example of the finding scores a state by how many of its records and field values the books hold, and the same example orders the acts, the seeds, and the candidate values (the example values come first, then the default of the field, then small numbers and the numbers that the spec names). The guide only orders the work, because the target is always checked by a real run: some transaction in which the rule of the finding fires and the settled end breaks the constraint of the finding (for a scheduled error, the firing must come from a tick). The bounds are 8 steps (each act, tick, or seed counts as one step, and the final step counts), 10 seconds per finding, and 20000 expanded states. A result is "witness found", "no witness within the bound" (with the bound that stopped the search), or "cannot search" (when the act that starts the finding has an actor, which the search cannot supply, or when a rule on the way to the target cannot be run).

Extensions of `TransactionRun`, none of which changes an existing behaviour (every one is off by default, and the existing tests pass unchanged):

- `isMember` and `scheduledFirings`, two public reading functions that tell whether a record belongs to the condition of a rule and which firings a tick of a schedule makes.
- The constructor option `releaseOptionalReferences`: a deletion sets the optional references that point at the deleted record to absent in the deleting commit (Reference sections 6 and 12 say that only a required reference holds). Without the option the pointer dangles, and a rule such as the moderation sweep (`seller is none`) never sees the orphan.
- The constructor option `readCompactFor`: the creation `Shape for <record> name: value` fills the one field of the new shape that takes the record. Without the option the run stops at such a creation. The membership example needs the option, because `SendWelcome` fires inside every sign-up.

The command lives in `src/main/kotlin/conditionsolver/WitnessCommand.kt`, and the tests in `src/test/kotlin/conditionsolver/tableau/WitnessSearchTest.kt` (with the spec `src/test/resources/witness/sweep-published.velle`).

## ERROR and SCHEDULED_ERROR findings

The length counts every step, including the final step that starts the finding. The sweep covered the Velle examples, the examples of this project, and every mutant (57 findings in all). Only the examples of this project and the mutants hold an ERROR or a SCHEDULED_ERROR; the Velle examples hold none.

| spec | rule | constraint | kind | witness result | length or bound | time |
|---|---|---|---|---|---|---|
| expense-reimbursement | Approve | `1: never (Claim where (exists Reimbursement for this) and (not (exists Receip...` | ERROR | witness found | 1 steps | 0 ms |
| expense-reimbursement | Reimburse | `1: never (Claim where (exists Reimbursement for this) and (not (exists Receip...` | ERROR | witness found | 1 steps | 0 ms |
| subscription-autotopup | Renew | `1: never (Account where (balance + creditLimit) < 0)` | SCHEDULED_ERROR | witness found | 3 steps | 1 ms |
| subscription-overdraw | Renew | `1: never (Account where (balance + creditLimit) < 0)` | SCHEDULED_ERROR | witness found | 3 steps | 0 ms |
| bk-dropped-other-not-self | Book | `1: never (StandingBooking where exists (StandingBooking as other where other....` | ERROR | witness found | 1 steps | 0 ms |
| bk-dropped-other-not-self | ApplyCancel | `3: booking: one Booking unique` | ERROR | no witness | the limit of 20000 states | 3486 ms |
| mem-flag-offbyone | ApplyCharge | `4: never (Member where count(OpenDelinquencyFlag where member == this) > 0)` | SCHEDULED_ERROR | witness found | 4 steps | 13 ms |
| mem-open-guard-dropped | ApplyCharge | `4: never (Member where count(OpenDelinquencyFlag where member == this) > 1)` | SCHEDULED_ERROR | no witness | the time limit of 10 seconds | 10005 ms |

Totals for the 8 findings: **6 witness found, 2 no witness within the bound, 0 cannot search.**

## The scorecard mutants that were caught with an error

Two mutants of the scorecard were caught with an ERROR or a SCHEDULED_ERROR (the other catches are REFUSED_AT_END findings or door refusals with a gap, which are not errors).

- **mem-flag-offbyone** (SCHEDULED_ERROR for ApplyCharge): the catch survives. The witness has four steps: a Plan, a SignUp (the rules AdmitMember and SendWelcome run), a tick of Monthly that creates a charge of 1 for the member, and a tick of Hourly in which ApplyCharge takes the balance to -1, OpenDelinquencyEpisode creates a flag, and constraint 4 breaks. The search found the sequence in 13 ms.
- **bk-dropped-other-not-self** (ERROR for Book): the catch survives. A single BookNow on empty books ends forbidden. The second ERROR of this mutant (ApplyCancel) has no witness, as explained below. That finding is true only vacuously, and the scorecard already called the finding "true and adds noise".

No true catch from the scorecard is lost.

## The known false alarm

**mem-open-guard-dropped, ApplyCharge:** the search found no witness, which is the right answer. The search stopped at the time limit after about 3400 states, none of which led to a member who has an open flag and a balance of zero. Two caveats: the stop was the time limit and not an exhausted space (the value pools make the space unbounded), so the result says "not found" and does not prove unreachability, and the REFUSED_AT_END finding for OpenDelinquencyEpisode in the same mutant also has no witness, for the same reason.

## Judgement on every "no witness" case

There is no "no witness" case among ERROR or SCHEDULED_ERROR findings on a real Velle example, because the Velle examples hold none. The two "no witness" cases among errors are on mutants:

1. **mem-open-guard-dropped, ApplyCharge: the state is unreachable (a false alarm).** Judgement from reading the mutant and from the run in `MutantRunsTest`: CloseDelinquencyEpisode resolves the open flag in the same transaction in which the member leaves Delinquent, so no settled state holds a member who is not delinquent with an open flag. The search agrees, but the agreement rests on a search that stopped at a time limit, so the reasoning decides the matter and the search supports it.
2. **bk-dropped-other-not-self, ApplyCancel: the state is unreachable, and the error is true only vacuously.** Judgement by reasoning: with the dropped conjunct, every booking breaks constraint 1, so Book always rolls back, no booking is ever saved, and no Cancel can name a booking. The constraint (the unique key on Cancellation) is then never broken in practice, although the checker's example (a booking that is already cancelled) is forbidden. The search made 20000 states, none of which held a booking. Whether this counts as a false alarm is a policy question for the project owner: the finding is true for the spec as written, yet no real input can reach it.

On the Velle examples, the REFUSED_AT_END findings that have no witness are listed in the next section, and each is judged there.

## REFUSED_AT_END findings (neutral, not errors)

Totals for the 49 findings: **19 witness found, 6 no witness within the bound, 24 cannot search.** The "cannot search" cases all come from acts that carry an actor (`by Administrator`, `by Staff`, `by LicensedPharmacist`), which the search has no way to supply. The same finding repeats in several pharmacy mutants because each mutant carries the whole pharmacy spec.

| spec | rule | constraint | kind | witness result | length or bound or reason | time |
|---|---|---|---|---|---|---|
| bookings | Book | `1: never (StandingBooking where exists (StandingBooking as other where (other...` | REFUSED_AT_END | witness found | 2 steps | 15 ms |
| bookings | ApplyCancel | `3: booking: one Booking unique` | REFUSED_AT_END | witness found | 3 steps | 8 ms |
| moderation | ApplyHandOver | `required reference Payout.seller, which holds a Seller record` | REFUSED_AT_END | witness found | 3 steps | 5 ms |
| pharmacy | RecordHire | `39: email: text unique` | REFUSED_AT_END | cannot search | the act HireStaff has an actor, which the search cannot supply | 10001 ms |
| pharmacy | RecordHire | `40: identityId: text unique` | REFUSED_AT_END | cannot search | the act HireStaff has an actor, which the search cannot supply | 10001 ms |
| pharmacy | RecordFill | `23: Fill requires fillNumber == count(prescription.fills where fillNumber <= ...` | REFUSED_AT_END | cannot search | the act FillPrescription has an actor, which the search cannot supply | 10001 ms |
| pharmacy | RecordVerification | `42: fill: one Fill unique` | REFUSED_AT_END | cannot search | the act VerifyFill has an actor, which the search cannot supply | 10001 ms |
| pharmacy | RecordPickup | `43: fill: one Fill unique` | REFUSED_AT_END | no witness | the time limit of 10 seconds | 10001 ms |
| invoice-settle-narrowed | ApplyPayment | `1: never (Invoice where (paid >= total) and (not settled))` | REFUSED_AT_END | witness found | 2 steps | 0 ms |
| loan-request | OpenLoan | `2: never (Loan where amount < 100)` | REFUSED_AT_END | witness found | 1 steps | 0 ms |
| parts-order | PlaceLine | `2: never (OrderLine where (quantity + freight) > 500)` | REFUSED_AT_END | witness found | 1 steps | 0 ms |
| permit-quota-boundary | CountEntry | `2: never (Permit where (used >= quota) and (not suspended))` | REFUSED_AT_END | witness found | 2 steps | 0 ms |
| seat-claim | TakeSeat | `2: number: integer unique` | REFUSED_AT_END | witness found | 2 steps | 0 ms |
| studio-reservation | ReserveStudio | `1: Reservation requires firstDay < lastDay` | REFUSED_AT_END | witness found | 1 steps | 0 ms |
| subscription-autotopup | TopUp | `1: never (Account where (balance + creditLimit) < 0)` | REFUSED_AT_END | witness found | 1 steps | 0 ms |
| bk-equality-swapped | Book | `1: never (StandingBooking where exists (StandingBooking as other where (this....` | REFUSED_AT_END | witness found | 2 steps | 0 ms |
| bk-equality-swapped | ApplyCancel | `3: booking: one Booking unique` | REFUSED_AT_END | witness found | 3 steps | 0 ms |
| bk-slot-compare-flipped | Book | `1: never (StandingBooking where exists (StandingBooking as other where (other...` | REFUSED_AT_END | witness found | 2 steps | 0 ms |
| bk-slot-compare-flipped | ApplyCancel | `3: booking: one Booking unique` | REFUSED_AT_END | witness found | 3 steps | 0 ms |
| mem-open-guard-dropped | OpenDelinquencyEpisode | `4: never (Member where count(OpenDelinquencyFlag where member == this) > 1)` | REFUSED_AT_END | no witness | the time limit of 10 seconds | 10001 ms |
| mem-selfreferral-widened | AdmitMember | `1: never SelfReferral` | REFUSED_AT_END | witness found | 3 steps | 1 ms |
| mod-close-refusal-dropped | ApplyClose | `required reference Payout.seller, which holds a Seller record` | REFUSED_AT_END | witness found | 3 steps | 1 ms |
| mod-close-refusal-dropped | ApplyHandOver | `required reference Payout.seller, which holds a Seller record` | REFUSED_AT_END | witness found | 3 steps | 0 ms |
| mod-handover-write-dropped | ApplyHandOver | `required reference Payout.seller, which holds a Seller record` | REFUSED_AT_END | witness found | 3 steps | 0 ms |
| mod-sweep-all-listings | ApplyHandOver | `required reference Payout.seller, which holds a Seller record` | REFUSED_AT_END | witness found | 3 steps | 0 ms |
| ph-correction-dropped-write | RecordHire | `39: email: text unique` | REFUSED_AT_END | cannot search | the act HireStaff has an actor, which the search cannot supply | 10001 ms |
| ph-correction-dropped-write | RecordHire | `40: identityId: text unique` | REFUSED_AT_END | cannot search | the act HireStaff has an actor, which the search cannot supply | 10001 ms |
| ph-correction-dropped-write | RecordFill | `23: Fill requires fillNumber == count(prescription.fills where fillNumber <= ...` | REFUSED_AT_END | cannot search | the act FillPrescription has an actor, which the search cannot supply | 10001 ms |
| ph-correction-dropped-write | RecordVerification | `42: fill: one Fill unique` | REFUSED_AT_END | cannot search | the act VerifyFill has an actor, which the search cannot supply | 10001 ms |
| ph-correction-dropped-write | RecordPickup | `43: fill: one Fill unique` | REFUSED_AT_END | no witness | the time limit of 10 seconds | 10001 ms |
| ph-fill-dispensable-received | RecordHire | `39: email: text unique` | REFUSED_AT_END | cannot search | the act HireStaff has an actor, which the search cannot supply | 10001 ms |
| ph-fill-dispensable-received | RecordHire | `40: identityId: text unique` | REFUSED_AT_END | cannot search | the act HireStaff has an actor, which the search cannot supply | 10001 ms |
| ph-fill-dispensable-received | RecordFill | `23: Fill requires fillNumber == count(prescription.fills where fillNumber <= ...` | REFUSED_AT_END | cannot search | the act FillPrescription has an actor, which the search cannot supply | 10001 ms |
| ph-fill-dispensable-received | RecordVerification | `42: fill: one Fill unique` | REFUSED_AT_END | cannot search | the act VerifyFill has an actor, which the search cannot supply | 10001 ms |
| ph-fill-dispensable-received | RecordPickup | `43: fill: one Fill unique` | REFUSED_AT_END | no witness | the time limit of 10 seconds | 10001 ms |
| ph-reorder-refusal-offbyone | RecordHire | `39: email: text unique` | REFUSED_AT_END | cannot search | the act HireStaff has an actor, which the search cannot supply | 10001 ms |
| ph-reorder-refusal-offbyone | RecordHire | `40: identityId: text unique` | REFUSED_AT_END | cannot search | the act HireStaff has an actor, which the search cannot supply | 10001 ms |
| ph-reorder-refusal-offbyone | ApplyReorderPoint | `7: never (Drug where reorderPoint < 0)` | REFUSED_AT_END | cannot search | the act SetReorderPoint has an actor, which the search cannot supply | 10001 ms |
| ph-reorder-refusal-offbyone | RecordFill | `23: Fill requires fillNumber == count(prescription.fills where fillNumber <= ...` | REFUSED_AT_END | cannot search | the act FillPrescription has an actor, which the search cannot supply | 10001 ms |
| ph-reorder-refusal-offbyone | RecordVerification | `42: fill: one Fill unique` | REFUSED_AT_END | cannot search | the act VerifyFill has an actor, which the search cannot supply | 10001 ms |
| ph-reorder-refusal-offbyone | RecordPickup | `43: fill: one Fill unique` | REFUSED_AT_END | no witness | the time limit of 10 seconds | 10001 ms |
| ph-reorder-write-minus-one | RecordHire | `39: email: text unique` | REFUSED_AT_END | cannot search | the act HireStaff has an actor, which the search cannot supply | 10001 ms |
| ph-reorder-write-minus-one | RecordHire | `40: identityId: text unique` | REFUSED_AT_END | cannot search | the act HireStaff has an actor, which the search cannot supply | 10001 ms |
| ph-reorder-write-minus-one | ApplyReorderPoint | `7: never (Drug where reorderPoint < 0)` | REFUSED_AT_END | cannot search | the act SetReorderPoint has an actor, which the search cannot supply | 10001 ms |
| ph-reorder-write-minus-one | RecordFill | `23: Fill requires fillNumber == count(prescription.fills where fillNumber <= ...` | REFUSED_AT_END | cannot search | the act FillPrescription has an actor, which the search cannot supply | 10001 ms |
| ph-reorder-write-minus-one | RecordVerification | `42: fill: one Fill unique` | REFUSED_AT_END | cannot search | the act VerifyFill has an actor, which the search cannot supply | 10001 ms |
| ph-reorder-write-minus-one | RecordPickup | `43: fill: one Fill unique` | REFUSED_AT_END | no witness | the time limit of 10 seconds | 10001 ms |
| ven-refusal-moved-to-constraint | RecordProduct | `2: never (Product where price < cost)` | REFUSED_AT_END | cannot search | the act ListProduct has an actor, which the search cannot supply | 1664 ms |
| ven-refusal-moved-to-constraint | ApplyPrice | `2: never (Product where price < cost)` | REFUSED_AT_END | cannot search | the act ChangePrice has an actor, which the search cannot supply | 1685 ms |

Judgement on the no-witness cases on a real Velle example (pharmacy, RecordPickup against the key on `Pickup.fill`): the search is too weak, and the error-free reading is unaffected because the finding is neutral. A pickup needs a fill, and a fill needs a prescription and staff, and every act on that chain has an actor, so the search cannot build the chain. Of the branches it did try, 10474 ended because a tick of Daily includes the rule NoticeExpiry in the exit form, and 1504 because ApplyAllergies reads a collection in value position, which the run cannot read. By reasoning only: a second pickup for one fill is a plain duplicate of the key and is reachable once a fill exists. The other four RecordPickup cases are the same finding repeated in the pharmacy mutants, and the sixth case is OpenDelinquencyEpisode in mem-open-guard-dropped, which has the unreachable state described above.

## What the trade looks like

Of the 8 errors, 6 gain a witness and 2 would fall to "could not tell": one is the known false alarm (the right outcome), and one is the vacuous ApplyCancel error. No scorecard catch among the errors is lost. Two limits apply to reading this too favourably. First, the Velle examples hold no errors at all, so the measurement says nothing about real specs, only about the examples and the mutants. Second, acts with an actor block the search entirely (24 of 49 neutral findings, and every pharmacy and vendors finding), so a witness rule would leave an error in such a spec as "could not tell" until the search can supply an actor. A third point is about cost: the false alarm cost the full 10 seconds, because the search cannot prove that no witness exists.

## Files

- `src/main/kotlin/conditionsolver/tableau/WitnessSearch.kt`: the search.
- `src/main/kotlin/conditionsolver/WitnessCommand.kt` and `Main.kt`: the flag `--witness` (with `--refusals`).
- `src/main/kotlin/conditionsolver/tableau/TransactionRun.kt`: the additions listed above.
- `src/test/kotlin/conditionsolver/tableau/WitnessSearchTest.kt` and `src/test/resources/witness/sweep-published.velle`: the tests.
