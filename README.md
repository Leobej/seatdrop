# seatdrop

[![build](https://github.com/leobej/seatdrop/actions/workflows/build.yml/badge.svg)](https://github.com/leobej/seatdrop/actions/workflows/build.yml)

A ticketing platform built to survive a seat drop: thousands of buyers racing for the same seats, and no seat ever sold twice.

> Work in progress. This repository grows from a plain Java seat engine into a secured, modular backend with Android apps. Each finished version gets a Git tag.

## Roadmap

- [ ] **v0, seat engine**: venue model, all-or-nothing holds with expiry, best-available seats, unit and property-based tests
- [ ] **v1, ticketing API on PostgreSQL**: seat locking, holds, checkout with a fake payment provider
- [ ] **v2, containerized with CI**: Docker image, and a compose file with a drop simulator
- [ ] **v3, refactored**: seat and order state machines, pricing strategies, a checkout validation chain
- [ ] **v4, survives a drop**: thousands of concurrent buyers, a virtual waiting room, a live seat map
- [ ] **v5, modular and secured**: checkout saga with an outbox, Keycloak, idempotent checkout, signed tickets
- [ ] **v6, Android apps**: a fan app with offline tickets, and a door scanner that verifies tickets offline

## Project layout

```
seatdrop/
├── engine/       seat engine: plain Java, no frameworks (v0)
├── api/          Spring Boot API (added in v1)
├── android/      Kotlin apps with their own Gradle build (added in v6)
├── docs/adr/     architecture decision records
└── gradle/       wrapper and version catalog (libs.versions.toml)
```

Inside `engine`, code is grouped by domain concept, not by technical layer:

| Package | What goes there |
|---|---|
| `io.github.leobej.seatdrop.engine.venue` | Venues, sections, rows and seats; the layout file loader |
| `io.github.leobej.seatdrop.engine.event` | Events and their price tiers |
| `io.github.leobej.seatdrop.engine.inventory` | Seat states, holds with expiry, sales, the best-available finder |

Tests mirror the same packages under `engine/src/test/java`.

## Build and test

Needs JDK 25. If it isn't installed, Gradle downloads it on the first build.

```bash
./gradlew build
```

On Windows, use `gradlew.bat build`.

## Start here

The tests to write next for v0 are in [docs/v0-test-list.md](docs/v0-test-list.md). Pick one, watch it fail, make it pass, refactor, commit.

## Tech stack

Java 25 · Gradle 9 · JUnit 6 · AssertJ

## License

[MIT](LICENSE)
