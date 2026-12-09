# Refinement map: membership

The map took 40 ms. Every relationship below is proven by the tableau, or shown by one of the tableau's sketches. Anything else is reported as not settled.

## Member

Member has 7 refinements. 1 refinement is always a case of another, 14 pairs partly overlap, 6 pairs are not settled.

### Hierarchy

- SelfReferral
- ActiveMember
- Delinquent
  - DeepDelinquent
- ChronicDelinquent
- MemberWithDisputedCharge
- LateEscalatedMember

### Pairs

| A | B | relationship | evidence |
|---|---|---|---|
| SelfReferral | ActiveMember | Not settled: whether SelfReferral and ActiveMember can overlap is not settled; whether SelfReferral is always an ActiveMember is not settled; ActiveMember can be outside SelfReferral, as shown; a record can be in neither, as shown. | Not settled, SelfReferral and ActiveMember together: no clash found, but the tableau did not reason about: this.referredBy == this<br>Not settled, SelfReferral outside ActiveMember: no clash found, but the tableau did not reason about: this.referredBy == this<br>Shown possible, ActiveMember outside SelfReferral: a sketch of 1 record (Member)<br>Shown possible, outside both: a sketch of 1 record (Member) |
| SelfReferral | Delinquent | Not settled: whether SelfReferral and Delinquent can overlap is not settled; whether SelfReferral is always a Delinquent is not settled; Delinquent can be outside SelfReferral, as shown; a record can be in neither, as shown. | Not settled, SelfReferral and Delinquent together: no clash found, but the tableau did not reason about: this.referredBy == this<br>Not settled, SelfReferral outside Delinquent: no clash found, but the tableau did not reason about: this.referredBy == this<br>Shown possible, Delinquent outside SelfReferral: a sketch of 1 record (Member)<br>Shown possible, outside both: a sketch of 1 record (Member) |
| SelfReferral | DeepDelinquent | Not settled: whether SelfReferral and DeepDelinquent can overlap is not settled; whether SelfReferral is always a DeepDelinquent is not settled; DeepDelinquent can be outside SelfReferral, as shown; a record can be in neither, as shown. | Not settled, SelfReferral and DeepDelinquent together: no clash found, but the tableau did not reason about: this.referredBy == this<br>Not settled, SelfReferral outside DeepDelinquent: no clash found, but the tableau did not reason about: this.referredBy == this<br>Shown possible, DeepDelinquent outside SelfReferral: a sketch of 1 record (Member)<br>Shown possible, outside both: a sketch of 1 record (Member) |
| SelfReferral | ChronicDelinquent | Not settled: whether SelfReferral and ChronicDelinquent can overlap is not settled; whether SelfReferral is always a ChronicDelinquent is not settled; ChronicDelinquent can be outside SelfReferral, as shown; a record can be in neither, as shown. | Not settled, SelfReferral and ChronicDelinquent together: no clash found, but the tableau did not reason about: this.referredBy == this<br>Not settled, SelfReferral outside ChronicDelinquent: no clash found, but the tableau did not reason about: this.referredBy == this<br>Shown possible, ChronicDelinquent outside SelfReferral: a sketch of 4 records (Member, DelinquencyFlag, DelinquencyFlag, DelinquencyFlag)<br>Shown possible, outside both: a sketch of 1 record (Member) |
| SelfReferral | MemberWithDisputedCharge | Not settled: whether SelfReferral and MemberWithDisputedCharge can overlap is not settled; whether SelfReferral is always a MemberWithDisputedCharge is not settled; MemberWithDisputedCharge can be outside SelfReferral, as shown; a record can be in neither, as shown. | Not settled, SelfReferral and MemberWithDisputedCharge together: no clash found, but the tableau did not reason about: this.referredBy == this<br>Not settled, SelfReferral outside MemberWithDisputedCharge: no clash found, but the tableau did not reason about: this.referredBy == this<br>Shown possible, MemberWithDisputedCharge outside SelfReferral: a sketch of 1 record (Member)<br>Shown possible, outside both: a sketch of 1 record (Member) |
| SelfReferral | LateEscalatedMember | Not settled: whether SelfReferral and LateEscalatedMember can overlap is not settled; whether SelfReferral is always a LateEscalatedMember is not settled; LateEscalatedMember can be outside SelfReferral, as shown; a record can be in neither, as shown. | Not settled, SelfReferral and LateEscalatedMember together: no clash found, but the tableau did not reason about: this.referredBy == this<br>Not settled, SelfReferral outside LateEscalatedMember: no clash found, but the tableau did not reason about: this.referredBy == this<br>Shown possible, LateEscalatedMember outside SelfReferral: a sketch of 3 records (Member, Ticket, Escalation)<br>Shown possible, outside both: a sketch of 1 record (Member) |
| ActiveMember | Delinquent | ActiveMember and Delinquent partly overlap. | Shown possible, ActiveMember and Delinquent together: a sketch of 1 record (Member)<br>Shown possible, ActiveMember outside Delinquent: a sketch of 1 record (Member)<br>Shown possible, Delinquent outside ActiveMember: a sketch of 1 record (Member)<br>Shown possible, outside both: a sketch of 1 record (Member) |
| ActiveMember | DeepDelinquent | ActiveMember and DeepDelinquent partly overlap. | Shown possible, ActiveMember and DeepDelinquent together: a sketch of 1 record (Member)<br>Shown possible, ActiveMember outside DeepDelinquent: a sketch of 1 record (Member)<br>Shown possible, DeepDelinquent outside ActiveMember: a sketch of 1 record (Member)<br>Shown possible, outside both: a sketch of 1 record (Member) |
| ActiveMember | ChronicDelinquent | ActiveMember and ChronicDelinquent partly overlap. | Shown possible, ActiveMember and ChronicDelinquent together: a sketch of 4 records (Member, DelinquencyFlag, DelinquencyFlag, DelinquencyFlag)<br>Shown possible, ActiveMember outside ChronicDelinquent: a sketch of 1 record (Member)<br>Shown possible, ChronicDelinquent outside ActiveMember: a sketch of 4 records (Member, DelinquencyFlag, DelinquencyFlag, DelinquencyFlag)<br>Shown possible, outside both: a sketch of 1 record (Member) |
| ActiveMember | MemberWithDisputedCharge | ActiveMember and MemberWithDisputedCharge partly overlap. | Shown possible, ActiveMember and MemberWithDisputedCharge together: a sketch of 1 record (Member)<br>Shown possible, ActiveMember outside MemberWithDisputedCharge: a sketch of 1 record (Member)<br>Shown possible, MemberWithDisputedCharge outside ActiveMember: a sketch of 1 record (Member)<br>Shown possible, outside both: a sketch of 1 record (Member) |
| ActiveMember | LateEscalatedMember | ActiveMember and LateEscalatedMember partly overlap. | Shown possible, ActiveMember and LateEscalatedMember together: a sketch of 3 records (Member, Ticket, Escalation)<br>Shown possible, ActiveMember outside LateEscalatedMember: a sketch of 1 record (Member)<br>Shown possible, LateEscalatedMember outside ActiveMember: a sketch of 3 records (Member, Ticket, Escalation)<br>Shown possible, outside both: a sketch of 1 record (Member) |
| Delinquent | DeepDelinquent | DeepDelinquent is always a Delinquent, and strictly so: some Delinquent is not a DeepDelinquent. | Shown possible, Delinquent and DeepDelinquent together: a sketch of 1 record (Member)<br>Shown possible, Delinquent outside DeepDelinquent: a sketch of 1 record (Member)<br>Proven impossible, DeepDelinquent outside Delinquent: this.balance < -100 (from part 1, through the definition of DeepDelinquent) and this.balance >= 0 (from part 2, through the negation of the definition of Delinquent) cannot both hold, because together they need a valu...<br>Shown possible, outside both: a sketch of 1 record (Member) |
| Delinquent | ChronicDelinquent | Delinquent and ChronicDelinquent partly overlap. | Shown possible, Delinquent and ChronicDelinquent together: a sketch of 4 records (Member, DelinquencyFlag, DelinquencyFlag, DelinquencyFlag)<br>Shown possible, Delinquent outside ChronicDelinquent: a sketch of 1 record (Member)<br>Shown possible, ChronicDelinquent outside Delinquent: a sketch of 4 records (Member, DelinquencyFlag, DelinquencyFlag, DelinquencyFlag)<br>Shown possible, outside both: a sketch of 1 record (Member) |
| Delinquent | MemberWithDisputedCharge | Delinquent and MemberWithDisputedCharge partly overlap. | Shown possible, Delinquent and MemberWithDisputedCharge together: a sketch of 1 record (Member)<br>Shown possible, Delinquent outside MemberWithDisputedCharge: a sketch of 1 record (Member)<br>Shown possible, MemberWithDisputedCharge outside Delinquent: a sketch of 1 record (Member)<br>Shown possible, outside both: a sketch of 1 record (Member) |
| Delinquent | LateEscalatedMember | Delinquent and LateEscalatedMember partly overlap. | Shown possible, Delinquent and LateEscalatedMember together: a sketch of 3 records (Member, Ticket, Escalation)<br>Shown possible, Delinquent outside LateEscalatedMember: a sketch of 1 record (Member)<br>Shown possible, LateEscalatedMember outside Delinquent: a sketch of 3 records (Member, Ticket, Escalation)<br>Shown possible, outside both: a sketch of 1 record (Member) |
| DeepDelinquent | ChronicDelinquent | DeepDelinquent and ChronicDelinquent partly overlap. | Shown possible, DeepDelinquent and ChronicDelinquent together: a sketch of 4 records (Member, DelinquencyFlag, DelinquencyFlag, DelinquencyFlag)<br>Shown possible, DeepDelinquent outside ChronicDelinquent: a sketch of 1 record (Member)<br>Shown possible, ChronicDelinquent outside DeepDelinquent: a sketch of 4 records (Member, DelinquencyFlag, DelinquencyFlag, DelinquencyFlag)<br>Shown possible, outside both: a sketch of 1 record (Member) |
| DeepDelinquent | MemberWithDisputedCharge | DeepDelinquent and MemberWithDisputedCharge partly overlap. | Shown possible, DeepDelinquent and MemberWithDisputedCharge together: a sketch of 1 record (Member)<br>Shown possible, DeepDelinquent outside MemberWithDisputedCharge: a sketch of 1 record (Member)<br>Shown possible, MemberWithDisputedCharge outside DeepDelinquent: a sketch of 1 record (Member)<br>Shown possible, outside both: a sketch of 1 record (Member) |
| DeepDelinquent | LateEscalatedMember | DeepDelinquent and LateEscalatedMember partly overlap. | Shown possible, DeepDelinquent and LateEscalatedMember together: a sketch of 3 records (Member, Ticket, Escalation)<br>Shown possible, DeepDelinquent outside LateEscalatedMember: a sketch of 1 record (Member)<br>Shown possible, LateEscalatedMember outside DeepDelinquent: a sketch of 3 records (Member, Ticket, Escalation)<br>Shown possible, outside both: a sketch of 1 record (Member) |
| ChronicDelinquent | MemberWithDisputedCharge | ChronicDelinquent and MemberWithDisputedCharge partly overlap. | Shown possible, ChronicDelinquent and MemberWithDisputedCharge together: a sketch of 4 records (Member, DelinquencyFlag, DelinquencyFlag, DelinquencyFlag)<br>Shown possible, ChronicDelinquent outside MemberWithDisputedCharge: a sketch of 4 records (Member, DelinquencyFlag, DelinquencyFlag, DelinquencyFlag)<br>Shown possible, MemberWithDisputedCharge outside ChronicDelinquent: a sketch of 1 record (Member)<br>Shown possible, outside both: a sketch of 1 record (Member) |
| ChronicDelinquent | LateEscalatedMember | ChronicDelinquent and LateEscalatedMember partly overlap. | Shown possible, ChronicDelinquent and LateEscalatedMember together: a sketch of 6 records (Member, DelinquencyFlag, DelinquencyFlag, DelinquencyFlag, Ticket, Escalation)<br>Shown possible, ChronicDelinquent outside LateEscalatedMember: a sketch of 4 records (Member, DelinquencyFlag, DelinquencyFlag, DelinquencyFlag)<br>Shown possible, LateEscalatedMember outside ChronicDelinquent: a sketch of 3 records (Member, Ticket, Escalation)<br>Shown possible, outside both: a sketch of 1 record (Member) |
| MemberWithDisputedCharge | LateEscalatedMember | MemberWithDisputedCharge and LateEscalatedMember partly overlap. | Shown possible, MemberWithDisputedCharge and LateEscalatedMember together: a sketch of 3 records (Member, Ticket, Escalation)<br>Shown possible, MemberWithDisputedCharge outside LateEscalatedMember: a sketch of 1 record (Member)<br>Shown possible, LateEscalatedMember outside MemberWithDisputedCharge: a sketch of 3 records (Member, Ticket, Escalation)<br>Shown possible, outside both: a sketch of 1 record (Member) |

### Diagram

```mermaid
graph TD
  SelfReferral["SelfReferral"]
  ActiveMember["ActiveMember"]
  Delinquent["Delinquent"]
  DeepDelinquent["DeepDelinquent"]
  ChronicDelinquent["ChronicDelinquent"]
  MemberWithDisputedCharge["MemberWithDisputedCharge"]
  LateEscalatedMember["LateEscalatedMember"]
  DeepDelinquent --> Delinquent
```

## Deposit

Deposit has 1 refinement. There are no pairs to compare.

### Hierarchy

- UnappliedDeposit

### Pairs

There are no pairs to compare.

### Diagram

```mermaid
graph TD
  UnappliedDeposit["UnappliedDeposit"]
```

## Charge

Charge has 1 refinement. There are no pairs to compare.

### Hierarchy

- UnappliedCharge

### Pairs

There are no pairs to compare.

### Diagram

```mermaid
graph TD
  UnappliedCharge["UnappliedCharge"]
```

## DelinquencyFlag

DelinquencyFlag has 1 refinement. There are no pairs to compare.

### Hierarchy

- OpenDelinquencyFlag

### Pairs

There are no pairs to compare.

### Diagram

```mermaid
graph TD
  OpenDelinquencyFlag["OpenDelinquencyFlag"]
```

## Ticket

Ticket has 7 refinements. 1 pair splits the Ticket records between them, 1 pair never overlaps without covering every record, 3 refinements are always cases of another, 14 pairs partly overlap.

### Hierarchy

- ClosedTicket
- OpenTicket
  - OverdueTicket
- Unassigned
  - UrgentQueue
- NeedsAttention
  - OverdueTicket (listed again, a case of several refinements)
  - HighPriority
  - UrgentQueue (listed again, a case of several refinements)

### Pairs

| A | B | relationship | evidence |
|---|---|---|---|
| ClosedTicket | OpenTicket | ClosedTicket and OpenTicket split the records between them: every record is in exactly one of the two. | Proven impossible, ClosedTicket and OpenTicket together: this must be a ClosedTicket (from part 1), and must not be one (from part 2, through the definition of OpenTicket).<br>Shown possible, ClosedTicket outside OpenTicket: a sketch of 2 records (Ticket, TicketClosure)<br>Shown possible, OpenTicket outside ClosedTicket: a sketch of 1 record (Ticket)<br>Proven impossible, outside both: this must be a ClosedTicket (from part 2, through the negation of the definition of OpenTicket), and must not be one (from part 1). |
| ClosedTicket | OverdueTicket | ClosedTicket and OverdueTicket never overlap. | Proven impossible, ClosedTicket and OverdueTicket together: this must be a ClosedTicket (from part 1), and must not be one (from part 2, through the definition of OpenTicket, through the definition of OverdueTicket).<br>Shown possible, ClosedTicket outside OverdueTicket: a sketch of 2 records (Ticket, TicketClosure)<br>Shown possible, OverdueTicket outside ClosedTicket: a sketch of 1 record (Ticket)<br>Shown possible, outside both: a sketch of 1 record (Ticket) |
| ClosedTicket | HighPriority | ClosedTicket and HighPriority partly overlap. | Shown possible, ClosedTicket and HighPriority together: a sketch of 2 records (Ticket, TicketClosure)<br>Shown possible, ClosedTicket outside HighPriority: a sketch of 2 records (Ticket, TicketClosure)<br>Shown possible, HighPriority outside ClosedTicket: a sketch of 1 record (Ticket)<br>Shown possible, outside both: a sketch of 1 record (Ticket) |
| ClosedTicket | Unassigned | ClosedTicket and Unassigned partly overlap. | Shown possible, ClosedTicket and Unassigned together: a sketch of 2 records (Ticket, TicketClosure)<br>Shown possible, ClosedTicket outside Unassigned: a sketch of 2 records (Ticket, TicketClosure)<br>Shown possible, Unassigned outside ClosedTicket: a sketch of 1 record (Ticket)<br>Shown possible, outside both: a sketch of 1 record (Ticket) |
| ClosedTicket | NeedsAttention | ClosedTicket and NeedsAttention partly overlap. | Shown possible, ClosedTicket and NeedsAttention together: a sketch of 2 records (Ticket, TicketClosure)<br>Shown possible, ClosedTicket outside NeedsAttention: a sketch of 2 records (Ticket, TicketClosure)<br>Shown possible, NeedsAttention outside ClosedTicket: a sketch of 1 record (Ticket)<br>Shown possible, outside both: a sketch of 1 record (Ticket) |
| ClosedTicket | UrgentQueue | ClosedTicket and UrgentQueue partly overlap. | Shown possible, ClosedTicket and UrgentQueue together: a sketch of 2 records (Ticket, TicketClosure)<br>Shown possible, ClosedTicket outside UrgentQueue: a sketch of 2 records (Ticket, TicketClosure)<br>Shown possible, UrgentQueue outside ClosedTicket: a sketch of 1 record (Ticket)<br>Shown possible, outside both: a sketch of 1 record (Ticket) |
| OpenTicket | OverdueTicket | OverdueTicket is always an OpenTicket, and strictly so: some OpenTicket is not an OverdueTicket. | Shown possible, OpenTicket and OverdueTicket together: a sketch of 1 record (Ticket)<br>Shown possible, OpenTicket outside OverdueTicket: a sketch of 1 record (Ticket)<br>Proven impossible, OverdueTicket outside OpenTicket: this must be an OpenTicket (from part 1, through the definition of OverdueTicket), and must not be one (from part 2).<br>Shown possible, outside both: a sketch of 2 records (Ticket, TicketClosure) |
| OpenTicket | HighPriority | OpenTicket and HighPriority partly overlap. | Shown possible, OpenTicket and HighPriority together: a sketch of 1 record (Ticket)<br>Shown possible, OpenTicket outside HighPriority: a sketch of 1 record (Ticket)<br>Shown possible, HighPriority outside OpenTicket: a sketch of 2 records (Ticket, TicketClosure)<br>Shown possible, outside both: a sketch of 2 records (Ticket, TicketClosure) |
| OpenTicket | Unassigned | OpenTicket and Unassigned partly overlap. | Shown possible, OpenTicket and Unassigned together: a sketch of 1 record (Ticket)<br>Shown possible, OpenTicket outside Unassigned: a sketch of 1 record (Ticket)<br>Shown possible, Unassigned outside OpenTicket: a sketch of 2 records (Ticket, TicketClosure)<br>Shown possible, outside both: a sketch of 2 records (Ticket, TicketClosure) |
| OpenTicket | NeedsAttention | OpenTicket and NeedsAttention partly overlap. | Shown possible, OpenTicket and NeedsAttention together: a sketch of 1 record (Ticket)<br>Shown possible, OpenTicket outside NeedsAttention: a sketch of 1 record (Ticket)<br>Shown possible, NeedsAttention outside OpenTicket: a sketch of 2 records (Ticket, TicketClosure)<br>Shown possible, outside both: a sketch of 2 records (Ticket, TicketClosure) |
| OpenTicket | UrgentQueue | OpenTicket and UrgentQueue partly overlap. | Shown possible, OpenTicket and UrgentQueue together: a sketch of 1 record (Ticket)<br>Shown possible, OpenTicket outside UrgentQueue: a sketch of 1 record (Ticket)<br>Shown possible, UrgentQueue outside OpenTicket: a sketch of 2 records (Ticket, TicketClosure)<br>Shown possible, outside both: a sketch of 2 records (Ticket, TicketClosure) |
| OverdueTicket | HighPriority | OverdueTicket and HighPriority partly overlap. | Shown possible, OverdueTicket and HighPriority together: a sketch of 1 record (Ticket)<br>Shown possible, OverdueTicket outside HighPriority: a sketch of 1 record (Ticket)<br>Shown possible, HighPriority outside OverdueTicket: a sketch of 2 records (Ticket, TicketClosure)<br>Shown possible, outside both: a sketch of 2 records (Ticket, TicketClosure) |
| OverdueTicket | Unassigned | OverdueTicket and Unassigned partly overlap. | Shown possible, OverdueTicket and Unassigned together: a sketch of 1 record (Ticket)<br>Shown possible, OverdueTicket outside Unassigned: a sketch of 1 record (Ticket)<br>Shown possible, Unassigned outside OverdueTicket: a sketch of 2 records (Ticket, TicketClosure)<br>Shown possible, outside both: a sketch of 2 records (Ticket, TicketClosure) |
| OverdueTicket | NeedsAttention | OverdueTicket is always a NeedsAttention, and strictly so: some NeedsAttention is not an OverdueTicket. | Shown possible, OverdueTicket and NeedsAttention together: a sketch of 1 record (Ticket)<br>Proven impossible, OverdueTicket outside NeedsAttention: this must be an OverdueTicket (from part 1), and must not be one (from part 2, through the negation of the definition of NeedsAttention).<br>Shown possible, NeedsAttention outside OverdueTicket: a sketch of 2 records (Ticket, TicketClosure)<br>Shown possible, outside both: a sketch of 2 records (Ticket, TicketClosure) |
| OverdueTicket | UrgentQueue | OverdueTicket and UrgentQueue partly overlap. | Shown possible, OverdueTicket and UrgentQueue together: a sketch of 1 record (Ticket)<br>Shown possible, OverdueTicket outside UrgentQueue: a sketch of 1 record (Ticket)<br>Shown possible, UrgentQueue outside OverdueTicket: a sketch of 2 records (Ticket, TicketClosure)<br>Shown possible, outside both: a sketch of 2 records (Ticket, TicketClosure) |
| HighPriority | Unassigned | HighPriority and Unassigned partly overlap. | Shown possible, HighPriority and Unassigned together: a sketch of 1 record (Ticket)<br>Shown possible, HighPriority outside Unassigned: a sketch of 1 record (Ticket)<br>Shown possible, Unassigned outside HighPriority: a sketch of 1 record (Ticket)<br>Shown possible, outside both: a sketch of 1 record (Ticket) |
| HighPriority | NeedsAttention | HighPriority is always a NeedsAttention, and strictly so: some NeedsAttention is not a HighPriority. | Shown possible, HighPriority and NeedsAttention together: a sketch of 1 record (Ticket)<br>Proven impossible, HighPriority outside NeedsAttention: this must be a HighPriority (from part 1), and must not be one (from part 2, through the negation of the definition of NeedsAttention).<br>Shown possible, NeedsAttention outside HighPriority: a sketch of 1 record (Ticket)<br>Shown possible, outside both: a sketch of 2 records (Ticket, TicketClosure) |
| HighPriority | UrgentQueue | HighPriority and UrgentQueue partly overlap. | Shown possible, HighPriority and UrgentQueue together: a sketch of 1 record (Ticket)<br>Shown possible, HighPriority outside UrgentQueue: a sketch of 1 record (Ticket)<br>Shown possible, UrgentQueue outside HighPriority: a sketch of 1 record (Ticket)<br>Shown possible, outside both: a sketch of 2 records (Ticket, TicketClosure) |
| Unassigned | NeedsAttention | Unassigned and NeedsAttention partly overlap. | Shown possible, Unassigned and NeedsAttention together: a sketch of 1 record (Ticket)<br>Shown possible, Unassigned outside NeedsAttention: a sketch of 2 records (Ticket, TicketClosure)<br>Shown possible, NeedsAttention outside Unassigned: a sketch of 1 record (Ticket)<br>Shown possible, outside both: a sketch of 2 records (Ticket, TicketClosure) |
| Unassigned | UrgentQueue | UrgentQueue is always an Unassigned, and strictly so: some Unassigned is not an UrgentQueue. | Shown possible, Unassigned and UrgentQueue together: a sketch of 1 record (Ticket)<br>Shown possible, Unassigned outside UrgentQueue: a sketch of 2 records (Ticket, TicketClosure)<br>Proven impossible, UrgentQueue outside Unassigned: this must be an Unassigned (from part 1, through the definition of UrgentQueue), and must not be one (from part 2).<br>Shown possible, outside both: a sketch of 1 record (Ticket) |
| NeedsAttention | UrgentQueue | UrgentQueue is always a NeedsAttention, and strictly so: some NeedsAttention is not an UrgentQueue. | Shown possible, NeedsAttention and UrgentQueue together: a sketch of 1 record (Ticket)<br>Shown possible, NeedsAttention outside UrgentQueue: a sketch of 1 record (Ticket)<br>Proven impossible, UrgentQueue outside NeedsAttention: this must be a NeedsAttention (from part 1, through the definition of UrgentQueue), and must not be one (from part 2).<br>Shown possible, outside both: a sketch of 2 records (Ticket, TicketClosure) |

### Diagram

```mermaid
graph TD
  ClosedTicket["ClosedTicket"]
  OpenTicket["OpenTicket"]
  OverdueTicket["OverdueTicket"]
  HighPriority["HighPriority"]
  Unassigned["Unassigned"]
  NeedsAttention["NeedsAttention"]
  UrgentQueue["UrgentQueue"]
  OverdueTicket --> OpenTicket
  OverdueTicket --> NeedsAttention
  HighPriority --> NeedsAttention
  UrgentQueue --> Unassigned
  UrgentQueue --> NeedsAttention
  ClosedTicket -. split .- OpenTicket
```

## AssignTicket

AssignTicket has 1 refinement. There are no pairs to compare.

### Hierarchy

- ApplicableAssignment

### Pairs

There are no pairs to compare.

### Diagram

```mermaid
graph TD
  ApplicableAssignment["ApplicableAssignment"]
```
