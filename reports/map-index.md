# Refinement maps of the examples

Each row counts the pairs of refinements over one spec, sorted into the relationships that the tableau could settle. Pairs that involve an empty refinement are not counted.

| spec | refinements | empty | pairs | same | always a | split | never overlap | partly overlap | not settled | skipped | ms |
|---|---|---|---|---|---|---|---|---|---|---|---|
| [batches](map-batches.md) | 4 | 0 | 6 | 0 | 0 | 0 | 3 | 3 | 0 | 1 | 126 |
| [billing](map-billing.md) | 8 | 0 | 11 | 0 | 1 | 1 | 3 | 6 | 0 | 0 | 116 |
| [00-billing](map-00-billing.md) | 8 | 0 | 11 | 0 | 1 | 1 | 3 | 6 | 0 | 0 | 72 |
| [01-tidy](map-01-tidy.md) | 8 | 0 | 11 | 0 | 1 | 1 | 3 | 6 | 0 | 0 | 38 |
| [02-discounts](map-02-discounts.md) | 8 | 0 | 11 | 0 | 1 | 1 | 3 | 6 | 0 | 0 | 28 |
| [03-remind-issued](map-03-remind-issued.md) | 8 | 0 | 11 | 0 | 2 | 1 | 3 | 5 | 0 | 0 | 25 |
| [04-nudge](map-04-nudge.md) | 8 | 0 | 11 | 0 | 2 | 1 | 3 | 5 | 0 | 0 | 27 |
| [05-zero-total-receipts](map-05-zero-total-receipts.md) | 8 | 0 | 11 | 0 | 2 | 1 | 3 | 5 | 0 | 0 | 24 |
| [06-payments-positive](map-06-payments-positive.md) | 8 | 0 | 11 | 0 | 2 | 1 | 3 | 5 | 0 | 0 | 24 |
| [bookings](map-bookings.md) | 3 | 0 | 1 | 0 | 1 | 0 | 0 | 0 | 0 | 0 | 4 |
| [enrollment](map-enrollment.md) | 5 | 0 | 4 | 0 | 0 | 0 | 0 | 0 | 4 | 0 | 6 |
| [gallery](map-gallery.md) | 4 | 0 | 1 | 0 | 0 | 1 | 0 | 0 | 0 | 4 | 3 |
| [loyalty](map-loyalty.md) | 3 | 0 | 1 | 0 | 0 | 0 | 0 | 0 | 1 | 0 | 3 |
| [membership](map-membership.md) | 18 | 1 | 36 | 0 | 6 | 1 | 1 | 28 | 0 | 0 | 63 |
| [moderation](map-moderation.md) | 4 | 0 | 3 | 0 | 0 | 1 | 0 | 2 | 0 | 0 | 2 |
| [orders](map-orders.md) | 2 | 0 | 1 | 0 | 0 | 0 | 0 | 0 | 1 | 1 | 2 |
| [partition_drift](map-partition_drift.md) | 8 | 0 | 5 | 0 | 2 | 2 | 1 | 0 | 0 | 0 | 3 |
| [payments](map-payments.md) | 25 | 0 | 97 | 0 | 11 | 1 | 17 | 68 | 0 | 2 | 611 |
| [peptides](map-peptides.md) | 44 | 0 | 61 | 0 | 14 | 8 | 2 | 37 | 0 | 2 | 459 |
| [pharmacy](map-pharmacy.md) | 53 | 0 | 120 | 0 | 20 | 7 | 35 | 54 | 4 | 2 | 1181 |
| [platelayout](map-platelayout.md) | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 0 |
| [shipping](map-shipping.md) | 2 | 0 | 1 | 0 | 0 | 0 | 1 | 0 | 0 | 0 | 0 |
| [vendors](map-vendors.md) | 2 | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 0 | 0 |
| total | 241 | 1 | 425 | 0 | 66 | 29 | 84 | 236 | 10 | 12 | 2817 |

Closing step, over every spec: 845 questions tried to close collections, 787 ended in a checked example, 58 did not, 226 members were added, 6 questions stopped at a cap, 2236 ms.
Failures by reason: 6 x a limit of the closing step was reached, 43 x the closed collections cannot meet the comparisons, 9 x the evaluator could not decide something about the example.
