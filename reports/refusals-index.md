# Refusals in the examples

Each spec was read for the rules that can leave a state that a constraint refuses at the end of a transaction. A spec is invalid only when the spec contradicts itself whatever the input, so an error is a rule for which every firing leaves a refused state and no rule in the chain of the rule repairs the state. The next column counts the rules for which every firing rolls back unless a rule in the chain repairs the state. The column after that counts the questions for which some input is refused when the transaction ends instead of at the door, which is not an error. "Could not tell" means that the written state has a form that the tableau does not follow yet, or that the tableau stopped. "Never fires" counts the rules whose trigger can never hold. The last two columns count advisories, which are not errors: a constraint that the rules already guarantee, and a refusal at the door that duplicates a constraint.

| spec | errors | every firing rolls back unless repaired | inputs refused at transaction end | could not tell | never fires | safe | guaranteed constraints | duplicated refusals | ms |
|---|---|---|---|---|---|---|---|---|---|
| [batches](refusals-batches.md) | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 1 |
| [billing](refusals-billing.md) | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 0 |
| [00-billing](refusals-00-billing.md) | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 0 |
| [01-tidy](refusals-01-tidy.md) | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 0 |
| [02-discounts](refusals-02-discounts.md) | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 0 |
| [03-remind-issued](refusals-03-remind-issued.md) | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 0 |
| [04-nudge](refusals-04-nudge.md) | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 0 |
| [05-zero-total-receipts](refusals-05-zero-total-receipts.md) | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 0 |
| [06-payments-positive](refusals-06-payments-positive.md) | 0 | 0 | 0 | 0 | 0 | 1 | 1 | 1 | 46 |
| [bookings](refusals-bookings.md) | 0 | 0 | 2 | 0 | 0 | 1 | 0 | 0 | 29 |
| [enrollment](refusals-enrollment.md) | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 0 |
| [gallery](refusals-gallery.md) | 0 | 0 | 0 | 1 | 0 | 0 | 0 | 0 | 0 |
| [loyalty](refusals-loyalty.md) | 0 | 0 | 0 | 0 | 0 | 1 | 1 | 0 | 1 |
| [membership](refusals-membership.md) | 0 | 0 | 0 | 0 | 0 | 4 | 2 | 0 | 6 |
| [moderation](refusals-moderation.md) | 0 | 0 | 1 | 0 | 0 | 1 | 0 | 0 | 11 |
| [orders](refusals-orders.md) | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 2 |
| [partition_drift](refusals-partition_drift.md) | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 0 |
| [payments](refusals-payments.md) | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 0 |
| [peptides](refusals-peptides.md) | 0 | 0 | 0 | 0 | 0 | 1 | 0 | 0 | 6 |
| [pharmacy](refusals-pharmacy.md) | 0 | 0 | 3 | 4 | 0 | 6 | 1 | 1 | 982 |
| [platelayout](refusals-platelayout.md) | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 0 |
| [shipping](refusals-shipping.md) | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 0 |
| [vendors](refusals-vendors.md) | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 0 |
| total | 0 | 0 | 6 | 5 | 0 | 15 | 5 | 2 | 1084 |

## Every error (every firing is refused)

None.

## Every advisory

- 06-payments-positive: the rules already guarantee 3: never (Payment where amount <= 0).
- 06-payments-positive: the refusal 2: never (SubmitPayment where amount <= 0) duplicates the constraint 3: never (Payment where amount <= 0), through the rule RecordPayment.
- loyalty: the rules already guarantee 1: never (Member where referrer == this).
- membership: the rules already guarantee 1: never SelfReferral.
- membership: the rules already guarantee 4: never (Member where count(OpenDelinquencyFlag where member == this) > 1).
- pharmacy: the rules already guarantee 25: never (Fill where quantity <= 0).
- pharmacy: the refusal 6: never (SetReorderPoint where reorderPoint < 0) duplicates the constraint 7: never (Drug where reorderPoint < 0), through the rule ApplyReorderPoint.
