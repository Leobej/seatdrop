# v0 test list

Tests to write for the seat engine, roughly in order. Write one test, watch it fail, make it pass with the simplest code, refactor, commit. Add new tests to this list as you think of them, and tick them off as they pass.

Use a fixed `Clock` (`Clock.fixed(...)`) wherever time matters.

## Venue layout

- [x] A seat id rejects invalid values (`SeatIdTest`, the example)
- [ ] A venue built from sections and rows knows its total number of seats
- [ ] Two seats with the same id in one venue are rejected
- [ ] A layout file with valid rows loads into a venue
- [ ] A layout file with bad rows produces an error report naming each bad line, without crashing

## Holds

- [ ] Every seat of a new event starts available
- [ ] Holding available seats marks them held for that customer
- [ ] A hold is all or nothing: if one requested seat is taken, no seat is held
- [ ] A customer can't hold more seats than the per-customer limit
- [ ] Releasing a hold makes its seats available again
- [ ] A hold expires at its deadline and its seats become available again
- [ ] A hold that reaches its deadline exactly is treated the way you decided (write the decision down)

## Sales

- [ ] Confirming a valid hold sells its seats
- [ ] Confirming an expired hold is rejected
- [ ] A sold seat can never be held again

## Best available

- [ ] Finds N adjacent free seats in a row
- [ ] Prefers the best section, by the order you define
- [ ] Stays within the requested price range
- [ ] Returns an empty result when no row has N adjacent free seats

## Invariants (property-based tests, topic 2)

- [ ] No seat is ever held or sold twice
- [ ] Available, held and sold seats always add up to the venue's capacity
