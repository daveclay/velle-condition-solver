# Refinement maps of the examples

Each row counts the pairs of refinements over one spec, sorted into the relationships that the tableau could settle. Pairs that involve an empty refinement are not counted.

| spec | refinements | empty | pairs | same | always a | split | never overlap | partly overlap | not settled | skipped | ms |
|---|---|---|---|---|---|---|---|---|---|---|---|
| [batches](map-batches.md) | 4 | 0 | 6 | 0 | 0 | 0 | 3 | 3 | 0 | 1 | 103 |
| [billing](map-billing.md) | 8 | 0 | 11 | 0 | 1 | 1 | 3 | 6 | 0 | 0 | 107 |
| [00-billing](map-00-billing.md) | 8 | 0 | 11 | 0 | 1 | 1 | 3 | 6 | 0 | 0 | 58 |
| [01-tidy](map-01-tidy.md) | 8 | 0 | 11 | 0 | 1 | 1 | 3 | 6 | 0 | 0 | 40 |
| [02-discounts](map-02-discounts.md) | 8 | 0 | 11 | 0 | 1 | 1 | 3 | 6 | 0 | 0 | 27 |
| [03-remind-issued](map-03-remind-issued.md) | 8 | 0 | 11 | 0 | 2 | 1 | 3 | 5 | 0 | 0 | 22 |
| [04-nudge](map-04-nudge.md) | 8 | 0 | 11 | 0 | 2 | 1 | 3 | 5 | 0 | 0 | 23 |
| [05-zero-total-receipts](map-05-zero-total-receipts.md) | 8 | 0 | 11 | 0 | 2 | 1 | 3 | 5 | 0 | 0 | 16 |
| [06-payments-positive](map-06-payments-positive.md) | 8 | 0 | 11 | 0 | 2 | 1 | 3 | 5 | 0 | 0 | 22 |
| [bookings](map-bookings.md) | 3 | 0 | 1 | 0 | 1 | 0 | 0 | 0 | 0 | 0 | 6 |
| [enrollment](map-enrollment.md) | 5 | 0 | 4 | 0 | 0 | 0 | 0 | 3 | 1 | 0 | 9 |
| [gallery](map-gallery.md) | 4 | 0 | 1 | 0 | 0 | 1 | 0 | 0 | 0 | 4 | 2 |
| [loyalty](map-loyalty.md) | 3 | 0 | 1 | 0 | 0 | 0 | 0 | 0 | 1 | 0 | 2 |
| [membership](map-membership.md) | 18 | 1 | 36 | 0 | 6 | 1 | 1 | 28 | 0 | 0 | 61 |
| [moderation](map-moderation.md) | 4 | 0 | 3 | 0 | 0 | 1 | 0 | 2 | 0 | 0 | 1 |
| [orders](map-orders.md) | 2 | 0 | 1 | 0 | 0 | 0 | 0 | 1 | 0 | 1 | 2 |
| [partition_drift](map-partition_drift.md) | 8 | 0 | 5 | 0 | 2 | 2 | 1 | 0 | 0 | 0 | 4 |
| [payments](map-payments.md) | 25 | 0 | 97 | 0 | 10 | 1 | 16 | 40 | 30 | 2 | 112 |
| [peptides](map-peptides.md) | 44 | 0 | 61 | 0 | 13 | 8 | 2 | 22 | 16 | 2 | 108 |
| [pharmacy](map-pharmacy.md) | 53 | 0 | 120 | 0 | 19 | 7 | 35 | 25 | 34 | 2 | 1088 |
| [platelayout](map-platelayout.md) | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 0 |
| [shipping](map-shipping.md) | 2 | 0 | 1 | 0 | 0 | 0 | 1 | 0 | 0 | 0 | 0 |
| [vendors](map-vendors.md) | 2 | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 0 |
| total | 241 | 1 | 425 | 0 | 63 | 29 | 83 | 168 | 82 | 12 | 1813 |

Closing step, over every spec: 886 questions tried to close collections, 676 ended in a checked example, 210 did not, 222 members were added, 33 questions stopped at a cap, 1481 ms.
Failures by reason: 173 x the evaluator could not decide something about the example, 33 x a limit of the closing step was reached, 4 x the closed collections cannot meet the comparisons.
