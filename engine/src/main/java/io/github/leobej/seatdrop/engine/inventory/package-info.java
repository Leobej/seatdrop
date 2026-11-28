/**
 * Seat availability for one event: the heart of version 0.
 *
 * <p>Seat states (available, held, sold) as a sealed interface, all-or-nothing holds with an
 * expiry time, per-customer limits, confirming a hold into a sale, and the best-available finder
 * for adjacent seats.
 *
 * <p>Time comes from an injected {@link java.time.Clock}, never from {@code Instant.now()}, so
 * expiry can be tested without waiting.
 */
package io.github.leobej.seatdrop.engine.inventory;
