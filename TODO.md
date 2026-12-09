# For Velle

## What `x is R` means when `x` is absent

The Reference does not say what a membership test means when the record it tests is absent. The question matters wherever a refinement tests a record reached through an optional field.

In the example below, a ticket may have no assignee:

```velle
act Staff {
  name: text
  onLeave: boolean
}

act Ticket {
  title: text
  assignee: one Staff?            -- a ticket may have no assignee yet
}

shape ActiveStaff = Staff where not onLeave

shape UnassignedTicket = Ticket where assignee is none
shape StaffedTicket    = Ticket where assignee is ActiveStaff
shape UnstaffedTicket  = Ticket where assignee is not ActiveStaff

shape UnassignedAndStaffed   = UnassignedTicket and StaffedTicket
shape UnassignedAndUnstaffed = UnassignedTicket and UnstaffedTicket
```

The question is whether a ticket with no assignee belongs to `UnstaffedTicket`, which a product owner would put as "Does an unassigned ticket show up in the unstaffed queue?"

### Reading 1: an absent record is in no refinement

When the assignee is absent, `assignee is ActiveStaff` is false, so `assignee is not ActiveStaff` is true. Every unassigned ticket is also an unstaffed ticket.

- `UnassignedAndStaffed` is contradictory: the assignee must be an `ActiveStaff`, but the assignee is absent.
- `UnassignedAndUnstaffed` can hold: any ticket with no assignee meets it.

This reading is what Velle means today, and the tableau follows this reading. Reference §10, "Membership of a refinement", says that `invoice is not IssuedInvoice` is "the same as `not (invoice is IssuedInvoice)`", and the parser turns `x is not R` into `not (x is R)`. Velle's logic has two values: a test on an absent value is false, never unknown, and `not` turns false into true.

### Reading 2: a membership test on an absent record does not hold either way

When the assignee is absent, both `assignee is ActiveStaff` and `assignee is not ActiveStaff` are false. An unassigned ticket is neither staffed nor unstaffed.

- `UnassignedAndStaffed` is contradictory, as in reading 1.
- `UnassignedAndUnstaffed` is also contradictory. An author who wants unassigned tickets in the unstaffed queue writes `assignee is none or assignee is not ActiveStaff`.

This reading matches how Velle already treats ordered comparisons: `amount <= 5` is false when `amount` is absent, even though `not (amount > 5)` is true. Adopting this reading means changing the language in one of two ways:

- Make `x is not R` mean "x is present and not in R", kept apart from `not (x is R)`, which stays a true negation. The Reference's sentence above and the parser would both change.
- Refuse a membership test on an optional value unless an earlier `is some` or `is none` test establishes whether the value is present, the way a plain `.` through an optional value is refused today. The author would then always state what an absent record means.

Undecided (Dave, 2026-12-09: on the fence between the two readings).

### What the example specs show

`--compare-readings` asks, for every refinement and rule that tests membership through an optional field, whether a record with that field empty can meet the condition under each reading. Over the 23 specs under `velle/examples`, no condition tests membership through an optional field, so the choice between the readings changes the meaning of none of the example specs. The specs declare many optional record fields (`assignee`, `referrer`, `card`, `previous`, `listing`, and others), but only test their presence, with `is some` and `is none`. Every `x is R` and `x is not R` test, including the complement pairs such as `ApplyDiscard` and `RefuseDiscard` in moderation, is on a required field. The question therefore arises only for new specs, such as the ticket example above. The report is in `reports/readings-comparison.md`.
