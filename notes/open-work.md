# Open work after the mutation test

The mutation test (notes/mutation-scorecard.md) found the gaps listed here. Each item says what was found, what was recommended, and what was decided. An item stays here until the work is done or dropped.

This note is the hub of a discussion with the project owner that began on 2026-12-12 and is being taken in parts. The notes that belong to the same discussion are notes/mutation-scorecard.md, which started the discussion, and notes/witness-measurement.md, which measures how many errors can be shown reachable from empty books.

## Decided principle: a false alarm is worse than "not checked" (2026-12-12)

A false alarm means that the author wrote a valid spec and cannot run the spec, because the validator was wrong. The validator is already accepted as unable to check everything, and a runtime failure can still happen where the validator cannot tell. So an error must be certain. When a false alarm is found, the first step is to look for a way to make the check narrow and accurate. Where the checker still cannot be certain, the spec is allowed and the finding is "could not tell". When a false alarm cannot be narrowed away and the spec reads poorly, an advisory can name the clearer spelling.

The witness search is the measurement that tests this principle against today's errors (notes/witness-measurement.md). The first run, on 2026-12-12, gave a witness for 6 of the 8 errors and scheduled errors, each in 13 ms or less, and lost no true catch from the scorecard. The two errors without a witness are the known false alarm in mem-open-guard-dropped and an error in bk-dropped-other-not-self that is true only vacuously: no booking can ever be saved, so no cancellation can name one. The real Velle examples have no errors at all, so the run says nothing yet about real specs. Of 49 neutral "refused at the end" findings, 24 could not be searched, because the search cannot supply the actor of an act such as `by Staff`. No finding changes until the project owner decides how witnesses are used.

## 1. A bound from the refusal of an act — done

The checker now tries the constants in the refusals of an act as bounds on the fields that the act's rules fill in (commit 2bd9115). The false scheduled error for ApplyDeposit in mem-flag-offbyone is gone.

## 2. Facts that two rules keep together — open

In mem-open-guard-dropped, the checker reports errors from a member who is not delinquent yet holds an open flag. No sequence of acts produces that member, because CloseDelinquencyEpisode resolves the flag in the same transaction in which the member leaves Delinquent. The fact spans two records and depends on two rules firing in one transaction. Recommendation: wait for the witness measurement, which will show how often this kind of false alarm happens.

## 3. A constraint over a sum that a rule adds to — open, recommended next

In ph-fill-dispensable-received, a fill can drive the stock of a lot below zero. A concrete run ends at -3. The constraint sums Fill records, and the checker declines to reason about a rule that adds to the sum, so the finding is "could not tell". Negative stock is a bug that authors really write, so this gap is the most valuable one to close after the witness work.

## 4. Kinds of breakage that the checker never asks about — partly decided

The Reference settles the semantics. A failed firing undoes the commit, and the act comes back refused. A rule behind `after commit` or a schedule leaves the record in place and fails at each firing.

- **`undeletable`.** Decided: a rule whose delete can reach a member of an `undeletable` refinement is an error, even when other firings delete harmlessly. Only firings that can actually happen count, not every firing that the trigger alone allows. The Velle check happens against the state that the firing reads, so the tree of consequences is not needed. The worked example of a valid spec that a naive check would reject is a listing that can be rejected only while a draft and published only while not rejected, with a sweep over rejected listings. That spec is valid and must not be flagged. Plan: build the check after the witness measurement, add the listing spec to examples/, and if the false alarm shows up in practice, prove facts that tie two fields of one record together by induction.
- **`frozen`.** Open question: should a rule that can write a frozen field of a member get the same strict test as `undeletable`? The recommendation is yes, built together with `undeletable`.
- **A required field given an absent value** (mem-open-trigger-narrowed). Recommendation: treat this together with item 2. The question is whether a rule can fire when its selection matches nothing. In the original membership spec, the answer is "no" only because of a fact that two rules keep together, so this check would raise a false alarm on the unmutated spec until item 2 is solved.

## 5. A finding that hides a broader bug — open, design question

In bk-slot-compare-flipped and mod-handover-write-dropped, the original spec already had a finding. The mutant made the problem broader, but the report kept the same rule, constraint, and kind, and changed only the example. Nothing tells the author that the change matters. Recommendation: leave this until the other items are done. A fix probably belongs in how findings are presented, not in what the checker proves.

## Other notes from the scorecard

- In mem-flag-offbyone, OpenDelinquencyEpisode is "could not tell", although every firing fails. The checker holds back because two other rules "may still be waiting to run". Neither rule can follow in the same transaction.
- Three catches are listed only under `--all-inputs`, and the default report shows only a count. For mem-selfreferral-widened, the classification "depends on the books" looks too cautious, because the refused configuration reads only a link field of the act.
- In mod-handover-write-dropped, the example act leaves out two required fields.
