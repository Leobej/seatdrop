# v0 test list

Tests to write for the seat engine, roughly in order. Write one test, watch it fail, make it pass with the simplest code, refactor, commit. Add new tests to this list as you think of them, and tick them off as they pass.

Use a fixed `Clock` (`Clock.fixed(...)`) wherever time matters, or the test `MutableClock` when a test needs to move time forward.

## Venue layout

- [x] A seat id rejects invalid values (`SeatIdTest`, the example)
- [x] A venue built from sections and rows knows its total number of seats
- [x] Two seats with the same id in one venue are rejected
- [x] A row with no seats is rejected
- [x] A row is numbered from seat 1, in order
- [x] A row that overlaps an existing seat is rejected and adds no seats
- [x] Seats next to each other in the same row are detected (`SeatId.isNextTo`)
- [ ] A layout file with valid rows loads into a venue
- [ ] A layout file with bad rows produces an error report naming each bad line, without crashing

## Holds

- [ ] Every seat of a new event starts available
- [ ] Holding available seats marks them held for that customer
- [x] A hold is all or nothing: if one requested seat is taken, no seat is held
- [x] A customer can't hold more seats than the per-customer limit (sold seats count too)
- [x] Releasing a hold makes its seats available again
- [x] Releasing a hold leaves other holds untouched
- [x] Released seats can be held by another customer
- [x] Releasing an expired hold doesn't free seats someone else holds now
- [x] Releasing an unknown hold is rejected
- [x] A released hold can't be confirmed
- [ ] A hold expires at its deadline and its seats become available again (not yet: `stateOf` still returns the expired `Held`)
- [x] A hold that reaches its deadline exactly counts as expired. **Decision:** a hold made at 10:00 for 10 minutes can still be confirmed at 10:09:59, but not at 10:10:00.

## Sales

- [x] Confirming a valid hold sells its seats
- [x] Confirming leaves seats outside the hold untouched
- [x] Confirming one second before the deadline succeeds
- [x] Confirming an expired hold is rejected
- [x] An expired hold can't buy seats someone else holds now
- [x] Confirming an unknown hold is rejected
- [x] A hold can't be confirmed twice
- [x] A sold seat can never be held again

## Best available

- [ ] Finds N adjacent free seats in a row
- [ ] Prefers the best section, by the order you define
- [ ] Stays within the requested price range
- [ ] Returns an empty result when no row has N adjacent free seats

## Invariants (property-based tests, topic 2)

- [ ] No seat is ever held or sold twice
- [ ] Available, held and sold seats always add up to the venue's capacity
