# Open work after the mutation test

The mutation test (notes/mutation-scorecard.md) found the gaps listed here. Each item says what was found, what was recommended, and what was decided. An item stays here until the work is done or dropped.

This note is the hub of a discussion with the project owner that began on 2026-12-12 and is being taken in parts. The notes that belong to the same discussion are notes/mutation-scorecard.md, which started the discussion, and notes/witness-measurement.md, which measures how many errors can be shown reachable from empty books.

## Decided principle: a false alarm is worse than "not checked" (2026-12-12)

A false alarm means that the author wrote a valid spec and cannot run the spec, because the validator was wrong. The validator is already accepted as unable to check everything, and a runtime failure can still happen where the validator cannot tell. So an error must be certain. When a false alarm is found, the first step is to look for a way to make the check narrow and accurate. Where the checker still cannot be certain, the spec is allowed and the finding is "could not tell". When a false alarm cannot be narrowed away and the spec reads poorly, an advisory can name the clearer spelling.

The witness search is the measurement that tests this principle against today's errors (notes/witness-measurement.md). The first run, on 2026-12-12, gave a witness for 6 of the 8 errors and scheduled errors, each in 13 ms or less, and lost no true catch from the scorecard. The two errors without a witness are the known false alarm in mem-open-guard-dropped and an error in bk-dropped-other-not-self that is true only vacuously: no booking can ever be saved, so no cancellation can name one. The real Velle examples have no errors at all, so the run says nothing yet about real specs. Of 49 neutral "refused at the end" findings, 24 could not be searched, because the search cannot supply the actor of an act such as `by Staff`. The project owner then decided how witnesses are used, and the next section records the rule.

## The witness rule is in place (2026-12-12)

An ERROR or SCHEDULED_ERROR finding stays an error only when the witness search finds a witness. A finding without a witness becomes COULD_NOT_TELL, with a reason that names the limit that stopped the search, or the reason that the search could not run. The report shows the witness as the proof, and shows a demoted finding under "Could not tell" with the suspected kind. A REFUSED_AT_END finding keeps its kind, and the report adds the witness when the search finds one. The search now supplies the actor of an act (see notes/witness-measurement.md, second run): a seeded first administrator, and the hires that follow. On the 8 errors, 6 keep the kind with a witness and 2 become COULD_NOT_TELL (the known false alarm in mem-open-guard-dropped, and the vacuous ApplyCancel in bk-dropped-other-not-self). Of the 49 neutral findings, 38 now have a witness, 11 have none within 8 steps and 10 seconds, and none is unsearched. The searches add 0 ms to the default reports of the Velle examples, and about 20 s to the all-inputs report of each pharmacy spec. The flags are `--witness-steps`, `--witness-seconds`, and `--no-witness`.

Two test expectations changed besides the two mutants of the scorecard (which had no test on the kind). In `CascadeTest`, the spec of the after-commit error had no act that makes an account active, so no sequence of transactions could fire the rule, and the spec now has such an act, which keeps the point of the test. In `ScheduledRulesTest`, the scheduled error whose concrete run reaches the depth bound is now COULD_NOT_TELL, because the run cannot settle and the search finds no witness, and the finding still shows its example and its suspected kind. Tests that need the raw answer of the tableau use `Refusals(conditions, witness = null)`.

Open points that the rule leaves: the search is too weak for some neutral findings (RecordPickup in pharmacy), and the search cannot run a rule that names the actor in its own header (`rule X when Product by Staff?`), so an error whose path goes through such a rule would become "could not tell". No example spec has such a rule.

## 1. A bound from the refusal of an act — done

The checker now tries the constants in the refusals of an act as bounds on the fields that the act's rules fill in (commit 2bd9115). The false scheduled error for ApplyDeposit in mem-flag-offbyone is gone.

## 2. Facts that two rules keep together — open

In mem-open-guard-dropped, the checker reports errors from a member who is not delinquent yet holds an open flag. No sequence of acts produces that member, because CloseDelinquencyEpisode resolves the flag in the same transaction in which the member leaves Delinquent. The fact spans two records and depends on two rules firing in one transaction. Recommendation: wait for the witness measurement, which will show how often this kind of false alarm happens.

## 3. A constraint over a sum that a rule adds to — done (2026-12-13)

The checker now follows a creation that joins a summed collection: the sum after the write is the sum before the write plus the summed field of the new record when the new record belongs to the collection (README.md, "A sum that a rule adds to"). In pharmacy, RecordFill and AdjustCount against constraint 9 are now safe, and the mutant ph-fill-dispensable-received is REFUSED_AT_END, with an example that the evaluator accepts and, with `--witness-steps 12`, a witness of 11 transactions. A rule that writes the summed field, deletes a record of the collection, or sums a field that the new record may leave absent stays "could not tell", and so does a filter that reads the created shape. The advisory note about refusal 11 and AdjustCount against constraint 9 is no longer "could not tell", but the advisory is still not reported: the check for a rule that repairs the state finds RecordFill in the chain of AdjustCount, so the check holds the advisory back. Whether RecordFill can really follow AdjustCount in one transaction is not settled here, because RecordFill is set off by a request that exists only in the commit of its arrival.

## 4. Kinds of breakage that the checker never asks about — partly decided

The Reference settles the semantics. A failed firing undoes the commit, and the act comes back refused. A rule behind `after commit` or a schedule leaves the record in place and fails at each firing.

- **`undeletable`.** Decided: a rule whose delete can reach a member of an `undeletable` refinement is an error, even when other firings delete harmlessly. Only firings that can actually happen count, not every firing that the trigger alone allows. The Velle check happens against the state that the firing reads, so the tree of consequences is not needed. The worked example of a valid spec that a naive check would reject is a listing that can be rejected only while a draft and published only while not rejected, with a sweep over rejected listings. That spec is valid and must not be flagged.
- **`frozen`.** Decided on 2026-12-12: a rule that can write a frozen field of a member gets the same strict test as `undeletable`, and the two checks are built together.
- **Built (2026-12-12).** Both checks run by default and have their own report section (README.md, "Writes that an `undeletable` or `frozen` refinement forbids"). The mutant mod-sweep-all-listings is now caught with a witness, and every real Velle example stays quiet. On the listing example (and the frozen counterpart `examples/invoice-void-frozen.velle`) the checker draws no error: the finding is "could not tell", suspected, because the search exhausts its bounds without a witness (0.3 s and 2.8 s), and the two-field induction is not built. The Reference says that "a rule reacting to the `Issuance` can tidy a field in the same commit", but evaluation.md makes such a reaction a commit of its own. Answered on 2026-12-13 (notes/question-frozen-tidy.md has the question): Velle refuses such a write today, and both the compiler and the runtime follow the evaluation model. The checker's strict reading therefore matches Velle, and no change is needed. The Reference sentence does not match the implementation, which is a matter for the Velle documentation, not for this project.
- **A required field given an absent value** (mem-open-trigger-narrowed). Recommendation: treat this together with item 2. The question is whether a rule can fire when its selection matches nothing. In the original membership spec, the answer is "no" only because of a fact that two rules keep together, so this check would raise a false alarm on the unmutated spec until item 2 is solved.

## 5. A finding that hides a broader bug — open, design question

In bk-slot-compare-flipped and mod-handover-write-dropped, the original spec already had a finding. The mutant made the problem broader, but the report kept the same rule, constraint, and kind, and changed only the example. Nothing tells the author that the change matters. Recommendation: leave this until the other items are done. A fix probably belongs in how findings are presented, not in what the checker proves.

## Other notes from the scorecard

- In mem-flag-offbyone, OpenDelinquencyEpisode is "could not tell", although every firing fails. The checker holds back because two other rules "may still be waiting to run". Neither rule can follow in the same transaction.
- Three catches are listed only under `--all-inputs`, and the default report shows only a count. For mem-selfreferral-widened, the classification "depends on the books" looks too cautious, because the refused configuration reads only a link field of the act.
- In mod-handover-write-dropped, the example act leaves out two required fields.
