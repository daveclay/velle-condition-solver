# Refusals: bookings

A constraint is a `never` or a `requires` over a kept shape, and the constraint must hold in the settled state at the end of a transaction. A required reference that points at a record also holds that record in place. A rule can write a state that a constraint refuses, and Velle then rolls the whole transaction back, including the act that started the transaction, and keeps no record of the refusal. A prohibition over a transient act is different: Velle checks the prohibition once, when the act arrives, so no rule can break the prohibition. For each rule and each constraint that the rule moves, the tableau asked two questions, starting from a state that the rule can read with the trigger of the rule holding. The first question is whether the state that the rule writes can meet the forbidden configuration. When the answer is yes, the second question is whether the rule can also write a state outside the forbidden configuration. A spec is invalid only when the spec contradicts itself whatever the input, so only a rule for which the second answer is no is an error: every firing of the rule leaves a state that the constraint refuses, and the rule can never succeed. When the second answer is yes, some input is refused when the transaction ends instead of at the door. Whether that matters depends on what the author wanted, so the report only says which inputs are refused and by which constraint.

## Summary

| answer | questions |
|---|---|
| error | 0 |
| every firing rolls back unless repaired | 0 |
| inputs refused at transaction end | 2 |
| rule can never fire | 0 |
| could not tell | 0 |
| safe | 1 |

The tableau took 29 ms.

## Errors

None.

## Every firing rolls back unless repaired

None.

## Inputs refused when the transaction ends

Each input described below is refused when the transaction ends, by the named constraint, instead of at the door. Other inputs that set off the same rule succeed, unless the text says that the tableau could not tell. These cases are not errors.

- **Book**, through the creation of a Booking record from { slot: slot, bookedFor: bookedFor }, against 1: never (StandingBooking where exists (StandingBooking as other where (other.slot == this.slot) and (not (other == this)))).
  An input that sets off the rule and leaves a state that the constraint refuses is refused when the transaction ends, by the constraint. Some other firing of the rule succeeds.

  An example of such an input (the state before the write, with the act and the records that the rule reads):

  ```
  #0 BookNow (this): slot=1970-01-01T00:00, bookedFor="text 1"
  #1 Booking (a Booking): slot=1970-01-01T00:00, bookedFor="text 2", bookedOn=2024-10-04T00:00
  ```
- **ApplyCancel**, through the creation of a Cancellation record from { booking: booking }, against 3: booking: one Booking unique.
  An input that sets off the rule and leaves a state that the constraint refuses is refused when the transaction ends, by the constraint. Some other firing of the rule succeeds.

  An example of such an input (the state before the write, with the act and the records that the rule reads):

  ```
  #0 Cancel (this): booking=#1
  #1 Booking (this.booking): slot=2024-10-04T00:00, bookedFor="text 1", bookedOn=2024-10-04T00:00
  #2 Cancellation (a Cancellation of this.booking): cancelledOn=2024-10-04T00:00, booking=#1
  ```

## Could not tell

None.

## Rules that can never fire

None.

## Safe

For each pair below, the tableau showed that the written state never meets the forbidden configuration, given the state that the rule reads.

| rule | constraint | write | state read |
|---|---|---|---|
| ApplyCancel | 1: never (StandingBooking where exists (StandingBooking as other where (other.slot == this.slot) and (not (other == this)))) | creating Cancellation records | all |

## Advisory: constraints that the rules already guarantee

None.

## Advisory: refusals that duplicate a constraint

None.

## Advisories that the tableau could not decide

None.

## Constraints that the tableau cannot read

None.
