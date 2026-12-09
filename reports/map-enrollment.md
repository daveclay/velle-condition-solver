# Refinement map: enrollment

The map took 1 ms, with prohibitions set to all. Every relationship below is proven by the tableau, or shown by one of the tableau's sketches. Anything else is reported as not settled.

## Student

Student has 3 refinements. 3 pairs partly overlap.

### Hierarchy

- Overloaded
- Untagged
- Honors

### Pairs

| A | B | relationship | evidence |
|---|---|---|---|
| Overloaded | Untagged | Overloaded and Untagged partly overlap. | Shown possible, Overloaded and Untagged together: a sketch of 4 records (Student, Course, Course, Course)<br>Shown possible, Overloaded outside Untagged: a sketch of 4 records (Student, Course, Course, Course)<br>Shown possible, Untagged outside Overloaded: a sketch of 1 record (Student)<br>Shown possible, outside both: a sketch of 1 record (Student) |
| Overloaded | Honors | Overloaded and Honors partly overlap. | Shown possible, Overloaded and Honors together: a sketch of 4 records (Student, Course, Course, Course)<br>Shown possible, Overloaded outside Honors: a sketch of 4 records (Student, Course, Course, Course)<br>Shown possible, Honors outside Overloaded: a sketch of 1 record (Student)<br>Shown possible, outside both: a sketch of 1 record (Student) |
| Untagged | Honors | Untagged and Honors partly overlap. | Shown possible, Untagged and Honors together: a sketch of 1 record (Student)<br>Shown possible, Untagged outside Honors: a sketch of 1 record (Student)<br>Shown possible, Honors outside Untagged: a sketch of 1 record (Student)<br>Shown possible, outside both: a sketch of 1 record (Student) |

### Diagram

```mermaid
graph TD
  Overloaded["Overloaded"]
  Untagged["Untagged"]
  Honors["Honors"]
```

## Course

Course has 2 refinements. 1 pair is not settled.

### Hierarchy

- ShortCourse
- EarlyCourse

### Pairs

| A | B | relationship | evidence |
|---|---|---|---|
| ShortCourse | EarlyCourse | Not settled: whether ShortCourse and EarlyCourse can overlap is not settled; whether ShortCourse is always an EarlyCourse is not settled; whether EarlyCourse is always a ShortCourse is not settled; whether a record can be in neither is not settled. | Not settled, ShortCourse and EarlyCourse together: no clash found, but the tableau did not reason about: this.term < 4 weeks; this.startsAt < "09:00"<br>Not settled, ShortCourse outside EarlyCourse: no clash found, but the tableau did not reason about: this.term < 4 weeks; not this.startsAt < "09:00"<br>Not settled, EarlyCourse outside ShortCourse: no clash found, but the tableau did not reason about: this.startsAt < "09:00"; this.term >= 4 weeks<br>Not settled, outside both: no clash found, but the tableau did not reason about: this.term >= 4 weeks; not this.startsAt < "09:00" |

### Diagram

```mermaid
graph TD
  ShortCourse["ShortCourse"]
  EarlyCourse["EarlyCourse"]
```
