# Refusals in the examples

Each spec was read for the rules that can leave a state that a constraint refuses at the end of a transaction. An error means that no rule that the rule sets off changes what the constraint reads. A rule that may roll back has such a repairing rule in its chain. "Could not tell" means that the written state has a form that the tableau does not follow yet, or that the tableau stopped.

| spec | errors | may roll back | could not tell | safe | ms |
|---|---|---|---|---|---|
| [batches](refusals-batches.md) | 0 | 0 | 0 | 0 | 1 |
| [billing](refusals-billing.md) | 0 | 0 | 0 | 0 | 0 |
| [00-billing](refusals-00-billing.md) | 0 | 0 | 0 | 0 | 0 |
| [01-tidy](refusals-01-tidy.md) | 0 | 0 | 0 | 0 | 0 |
| [02-discounts](refusals-02-discounts.md) | 0 | 0 | 0 | 0 | 0 |
| [03-remind-issued](refusals-03-remind-issued.md) | 0 | 0 | 0 | 0 | 0 |
| [04-nudge](refusals-04-nudge.md) | 0 | 0 | 0 | 0 | 0 |
| [05-zero-total-receipts](refusals-05-zero-total-receipts.md) | 0 | 0 | 0 | 0 | 0 |
| [06-payments-positive](refusals-06-payments-positive.md) | 0 | 0 | 0 | 1 | 16 |
| [bookings](refusals-bookings.md) | 2 | 0 | 0 | 1 | 41 |
| [enrollment](refusals-enrollment.md) | 0 | 0 | 0 | 0 | 0 |
| [gallery](refusals-gallery.md) | 0 | 0 | 1 | 0 | 0 |
| [loyalty](refusals-loyalty.md) | 0 | 0 | 0 | 1 | 0 |
| [membership](refusals-membership.md) | 0 | 0 | 0 | 4 | 2 |
| [moderation](refusals-moderation.md) | 1 | 0 | 0 | 1 | 1 |
| [orders](refusals-orders.md) | 0 | 0 | 0 | 0 | 0 |
| [partition_drift](refusals-partition_drift.md) | 0 | 0 | 0 | 0 | 0 |
| [payments](refusals-payments.md) | 0 | 0 | 0 | 0 | 0 |
| [peptides](refusals-peptides.md) | 0 | 0 | 0 | 1 | 7 |
| [pharmacy](refusals-pharmacy.md) | 3 | 0 | 4 | 6 | 418 |
| [platelayout](refusals-platelayout.md) | 0 | 0 | 0 | 0 | 0 |
| [shipping](refusals-shipping.md) | 0 | 0 | 0 | 0 | 0 |
| [vendors](refusals-vendors.md) | 0 | 0 | 0 | 0 | 0 |
| total | 6 | 0 | 5 | 15 | 486 |

## Every error

- bookings: the rule Book against 1: never (StandingBooking where exists (StandingBooking as other where (other.slot == this.slot) and (not (other == this)))).
- bookings: the rule ApplyCancel against 3: booking: one Booking unique.
- moderation: the rule ApplyHandOver against required reference Payout.seller, which holds a Seller record.
- pharmacy: the rule RecordFill against 23: Fill requires fillNumber == count(prescription.fills where fillNumber <= this.fillNumber).
- pharmacy: the rule RecordVerification against 42: fill: one Fill unique.
- pharmacy: the rule RecordPickup against 43: fill: one Fill unique.
