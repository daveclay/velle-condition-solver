# Refinement map: 00-billing

The map took 12 ms, with prohibitions set to all. Every relationship below is proven by the tableau, or shown by one of the tableau's sketches. Anything else is reported as not settled.

## Invoice

Invoice has 5 refinements. 3 pairs never overlap without covering every record, 1 refinement is always a case of another, 1 pair partly overlaps, 5 pairs are not settled.

### Hierarchy

- PaidInvoice
- OverdueInvoice
  - ActionableOverdue
- IssuedInvoice
- ArchivedInvoice

### Pairs

| A | B | relationship | evidence |
|---|---|---|---|
| PaidInvoice | OverdueInvoice | PaidInvoice and OverdueInvoice never overlap. | Proven impossible, PaidInvoice and OverdueInvoice together: this.balance (= (this.total (= sum(#1 LineItem related to this by LineItem.invoice, amount)) - sum(#2 Payment related to this by Payment.invoice, amount))) <= 0 must hold (from part 1, through the definition of PaidIn...<br>Not settled, PaidInvoice outside OverdueInvoice: no clash found, but the tableau did not reason about: this.total (= sum(#1 LineItem related to this by LineItem.invoice, amount)) > 0; this.balance (= (this.total (= sum(#1 LineItem related to this by LineItem.invoice, amount)) - sum(#2 Payment related to this by Payment...<br>Not settled, OverdueInvoice outside PaidInvoice: no clash found, but the tableau did not reason about: this.balance (= (this.total (= sum(#1 LineItem related to this by LineItem.invoice, amount)) - sum(#2 Payment related to this by Payment.invoice, amount))) > 0<br>Not settled, outside both: no clash found, but the tableau did not reason about: this.total (= sum(#1 LineItem related to this by LineItem.invoice, amount)) <= 0; this.balance (= (this.total (= sum(#1 LineItem related to this by LineItem.invoice, amount)) - sum(#2 Payment related to this by Paymen... |
| PaidInvoice | ActionableOverdue | PaidInvoice and ActionableOverdue never overlap. | Proven impossible, PaidInvoice and ActionableOverdue together: this.balance (= (this.total (= sum(#1 LineItem related to this by LineItem.invoice, amount)) - sum(#2 Payment related to this by Payment.invoice, amount))) <= 0 must hold (from part 1, through the definition of PaidIn...<br>Not settled, PaidInvoice outside ActionableOverdue: no clash found, but the tableau did not reason about: this.total (= sum(#1 LineItem related to this by LineItem.invoice, amount)) > 0; this.balance (= (this.total (= sum(#1 LineItem related to this by LineItem.invoice, amount)) - sum(#2 Payment related to this by Payment...<br>Not settled, ActionableOverdue outside PaidInvoice: no clash found, but the tableau did not reason about: this.balance (= (this.total (= sum(#1 LineItem related to this by LineItem.invoice, amount)) - sum(#2 Payment related to this by Payment.invoice, amount))) > 0<br>Not settled, outside both: no clash found, but the tableau did not reason about: this.total (= sum(#1 LineItem related to this by LineItem.invoice, amount)) <= 0; this.balance (= (this.total (= sum(#1 LineItem related to this by LineItem.invoice, amount)) - sum(#2 Payment related to this by Paymen... |
| PaidInvoice | IssuedInvoice | Not settled: whether PaidInvoice and IssuedInvoice can overlap is not settled; whether PaidInvoice is always an IssuedInvoice is not settled; whether IssuedInvoice is always a PaidInvoice is not settled; whether a record can be in neither is not settled. | Not settled, PaidInvoice and IssuedInvoice together: no clash found, but the tableau did not reason about: this.total (= sum(#1 LineItem related to this by LineItem.invoice, amount)) > 0; this.balance (= (this.total (= sum(#1 LineItem related to this by LineItem.invoice, amount)) - sum(#2 Payment related to this by Payment...<br>Not settled, PaidInvoice outside IssuedInvoice: no clash found, but the tableau did not reason about: this.total (= sum(#1 LineItem related to this by LineItem.invoice, amount)) > 0; this.balance (= (this.total (= sum(#1 LineItem related to this by LineItem.invoice, amount)) - sum(#2 Payment related to this by Payment...<br>Not settled, IssuedInvoice outside PaidInvoice: no clash found, but the tableau did not reason about: this.total (= sum(#1 LineItem related to this by LineItem.invoice, amount)) <= 0<br>Not settled, outside both: no clash found, but the tableau did not reason about: this.total (= sum(#1 LineItem related to this by LineItem.invoice, amount)) <= 0 |
| PaidInvoice | ArchivedInvoice | Not settled: whether PaidInvoice and ArchivedInvoice can overlap is not settled; whether PaidInvoice is always an ArchivedInvoice is not settled; whether ArchivedInvoice is always a PaidInvoice is not settled; whether a record can be in neither is not settled. | Not settled, PaidInvoice and ArchivedInvoice together: no clash found, but the tableau did not reason about: this.total (= sum(#1 LineItem related to this by LineItem.invoice, amount)) > 0; this.balance (= (this.total (= sum(#1 LineItem related to this by LineItem.invoice, amount)) - sum(#2 Payment related to this by Payment...<br>Not settled, PaidInvoice outside ArchivedInvoice: no clash found, but the tableau did not reason about: this.total (= sum(#1 LineItem related to this by LineItem.invoice, amount)) > 0; this.balance (= (this.total (= sum(#1 LineItem related to this by LineItem.invoice, amount)) - sum(#2 Payment related to this by Payment...<br>Not settled, ArchivedInvoice outside PaidInvoice: no clash found, but the tableau did not reason about: this.total (= sum(#1 LineItem related to this by LineItem.invoice, amount)) <= 0<br>Not settled, outside both: no clash found, but the tableau did not reason about: this.total (= sum(#1 LineItem related to this by LineItem.invoice, amount)) <= 0 |
| OverdueInvoice | ActionableOverdue | ActionableOverdue is always an OverdueInvoice, and the two are possibly the same records, because the tableau did not settle whether an OverdueInvoice can be outside ActionableOverdue. | Not settled, OverdueInvoice and ActionableOverdue together: no clash found, but the tableau did not reason about: this.balance (= (this.total (= sum(#1 LineItem related to this by LineItem.invoice, amount)) - sum(#2 Payment related to this by Payment.invoice, amount))) > 0<br>Not settled, OverdueInvoice outside ActionableOverdue: no clash found, but the tableau did not reason about: this.balance (= (this.total (= sum(#1 LineItem related to this by LineItem.invoice, amount)) - sum(#2 Payment related to this by Payment.invoice, amount))) > 0<br>Proven impossible, ActionableOverdue outside OverdueInvoice: this must be an OverdueInvoice (from part 1, through the definition of ActionableOverdue), and must not be one (from part 2).<br>Not settled, outside both: no clash found, but the tableau did not reason about: this.balance (= (this.total (= sum(#1 LineItem related to this by LineItem.invoice, amount)) - sum(#2 Payment related to this by Payment.invoice, amount))) <= 0 |
| OverdueInvoice | IssuedInvoice | Not settled: whether OverdueInvoice and IssuedInvoice can overlap is not settled; whether OverdueInvoice is always an IssuedInvoice is not settled; whether IssuedInvoice is always an OverdueInvoice is not settled; whether a record can be in neither is not settled. | Not settled, OverdueInvoice and IssuedInvoice together: no clash found, but the tableau did not reason about: this.balance (= (this.total (= sum(#1 LineItem related to this by LineItem.invoice, amount)) - sum(#2 Payment related to this by Payment.invoice, amount))) > 0<br>Not settled, OverdueInvoice outside IssuedInvoice: no clash found, but the tableau did not reason about: this.balance (= (this.total (= sum(#1 LineItem related to this by LineItem.invoice, amount)) - sum(#2 Payment related to this by Payment.invoice, amount))) > 0<br>Not settled, IssuedInvoice outside OverdueInvoice: no clash found, but the tableau did not reason about: this.balance (= (this.total (= sum(#1 LineItem related to this by LineItem.invoice, amount)) - sum(#2 Payment related to this by Payment.invoice, amount))) <= 0<br>Not settled, outside both: no clash found, but the tableau did not reason about: this.balance (= (this.total (= sum(#1 LineItem related to this by LineItem.invoice, amount)) - sum(#2 Payment related to this by Payment.invoice, amount))) <= 0 |
| OverdueInvoice | ArchivedInvoice | Not settled: whether OverdueInvoice and ArchivedInvoice can overlap is not settled; whether OverdueInvoice is always an ArchivedInvoice is not settled; whether ArchivedInvoice is always an OverdueInvoice is not settled; whether a record can be in neither is not settled. | Not settled, OverdueInvoice and ArchivedInvoice together: no clash found, but the tableau did not reason about: this.balance (= (this.total (= sum(#1 LineItem related to this by LineItem.invoice, amount)) - sum(#2 Payment related to this by Payment.invoice, amount))) > 0<br>Not settled, OverdueInvoice outside ArchivedInvoice: no clash found, but the tableau did not reason about: this.balance (= (this.total (= sum(#1 LineItem related to this by LineItem.invoice, amount)) - sum(#2 Payment related to this by Payment.invoice, amount))) > 0<br>Not settled, ArchivedInvoice outside OverdueInvoice: no clash found, but the tableau did not reason about: this.balance (= (this.total (= sum(#1 LineItem related to this by LineItem.invoice, amount)) - sum(#2 Payment related to this by Payment.invoice, amount))) <= 0<br>Not settled, outside both: no clash found, but the tableau did not reason about: this.balance (= (this.total (= sum(#1 LineItem related to this by LineItem.invoice, amount)) - sum(#2 Payment related to this by Payment.invoice, amount))) <= 0 |
| ActionableOverdue | IssuedInvoice | Not settled: whether ActionableOverdue and IssuedInvoice can overlap is not settled; whether ActionableOverdue is always an IssuedInvoice is not settled; whether IssuedInvoice is always an ActionableOverdue is not settled; whether a record can be in neither is not settled. | Not settled, ActionableOverdue and IssuedInvoice together: no clash found, but the tableau did not reason about: this.balance (= (this.total (= sum(#1 LineItem related to this by LineItem.invoice, amount)) - sum(#2 Payment related to this by Payment.invoice, amount))) > 0<br>Not settled, ActionableOverdue outside IssuedInvoice: no clash found, but the tableau did not reason about: this.balance (= (this.total (= sum(#1 LineItem related to this by LineItem.invoice, amount)) - sum(#2 Payment related to this by Payment.invoice, amount))) > 0<br>Not settled, IssuedInvoice outside ActionableOverdue: no clash found, but the tableau did not reason about: this.balance (= (this.total (= sum(#1 LineItem related to this by LineItem.invoice, amount)) - sum(#2 Payment related to this by Payment.invoice, amount))) <= 0<br>Not settled, outside both: no clash found, but the tableau did not reason about: this.balance (= (this.total (= sum(#1 LineItem related to this by LineItem.invoice, amount)) - sum(#2 Payment related to this by Payment.invoice, amount))) <= 0 |
| ActionableOverdue | ArchivedInvoice | ActionableOverdue and ArchivedInvoice never overlap. | Proven impossible, ActionableOverdue and ArchivedInvoice together: this must be an ArchivedInvoice (from part 2), and must not be one (from part 1, through the definition of ActionableOverdue).<br>Not settled, ActionableOverdue outside ArchivedInvoice: no clash found, but the tableau did not reason about: this.balance (= (this.total (= sum(#1 LineItem related to this by LineItem.invoice, amount)) - sum(#2 Payment related to this by Payment.invoice, amount))) > 0<br>Shown possible, ArchivedInvoice outside ActionableOverdue: a sketch of 2 records (Invoice, ArchiveRequest)<br>Not settled, outside both: no clash found, but the tableau did not reason about: this.balance (= (this.total (= sum(#1 LineItem related to this by LineItem.invoice, amount)) - sum(#2 Payment related to this by Payment.invoice, amount))) <= 0 |
| IssuedInvoice | ArchivedInvoice | IssuedInvoice and ArchivedInvoice partly overlap. | Shown possible, IssuedInvoice and ArchivedInvoice together: a sketch of 3 records (Invoice, Issuance, ArchiveRequest)<br>Shown possible, IssuedInvoice outside ArchivedInvoice: a sketch of 2 records (Invoice, Issuance)<br>Shown possible, ArchivedInvoice outside IssuedInvoice: a sketch of 2 records (Invoice, ArchiveRequest)<br>Shown possible, outside both: a sketch of 1 record (Invoice) |

### Diagram

```mermaid
graph TD
  PaidInvoice["PaidInvoice"]
  OverdueInvoice["OverdueInvoice"]
  ActionableOverdue["ActionableOverdue"]
  IssuedInvoice["IssuedInvoice"]
  ArchivedInvoice["ArchivedInvoice"]
  ActionableOverdue --> OverdueInvoice
  OverdueInvoice -. never overlap .- PaidInvoice
  ActionableOverdue -. never overlap .- ArchivedInvoice
```

## Receipt

Receipt has 1 refinement. There are no pairs to compare.

### Hierarchy

- UnemailedReceipt

### Pairs

There are no pairs to compare.

### Diagram

```mermaid
graph TD
  UnemailedReceipt["UnemailedReceipt"]
```

## ChangeDueDate

ChangeDueDate has 2 refinements. 1 pair splits the ChangeDueDate records between them.

### Hierarchy

- ApplicableDueChange
- RefusedDueChange

### Pairs

| A | B | relationship | evidence |
|---|---|---|---|
| ApplicableDueChange | RefusedDueChange | ApplicableDueChange and RefusedDueChange split the records between them: every record is in exactly one of the two. | Proven impossible, ApplicableDueChange and RefusedDueChange together: this.invoice must be an IssuedInvoice (from part 2, through the definition of RefusedDueChange), and must not be one (from part 1, through the definition of ApplicableDueChange).<br>Shown possible, ApplicableDueChange outside RefusedDueChange: a sketch of 2 records (ChangeDueDate, Invoice)<br>Shown possible, RefusedDueChange outside ApplicableDueChange: a sketch of 3 records (ChangeDueDate, Invoice, Issuance)<br>Proven impossible, outside both: this.invoice must be an IssuedInvoice (from part 1, through the negation of the definition of ApplicableDueChange), and must not be one (from part 2, through the negation of the definition of RefusedDueChange). |

### Diagram

```mermaid
graph TD
  ApplicableDueChange["ApplicableDueChange"]
  RefusedDueChange["RefusedDueChange"]
  ApplicableDueChange -. split .- RefusedDueChange
```
