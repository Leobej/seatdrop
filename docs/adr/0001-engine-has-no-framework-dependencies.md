# 1. The seat engine has no framework dependencies

Date: 2026-11-15

## Status

Accepted

## Context

The seat engine holds the core rules: seat states, holds with expiry, sales and the best-available finder. Later versions put it behind a Spring Boot API, a drop simulator and Android clients. Business rules tied to a framework are slow to test, hard to reuse and change whenever the framework does.

## Decision

The `engine` module uses only the Java standard library at runtime. Test libraries (JUnit, AssertJ) are allowed. Frameworks such as Spring live in outer modules like `api`, which depend on `engine`, never the other way round.

## Consequences

- Engine tests run in milliseconds, with no application context or database.
- The same engine can serve the API, the simulator and any future client.
- Outer modules need adapters that map between the engine's types and theirs.
- Inside the engine, dependencies are passed through constructors by hand instead of being injected by a framework.

---

Record each significant decision in a new file here: `NNNN-short-title.md`, with the same four sections.
