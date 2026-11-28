package io.github.leobej.seatdrop.engine.venue;

import java.util.Objects;

/**
 * Identifies one seat in a venue, for example section A, row 12, seat 7.
 *
 * <p>Also an example of this project's conventions: an immutable record that validates its
 * own state, so an invalid {@code SeatId} can never exist.
 */
public record SeatId(String section, String row, int number) {

    public SeatId {
        requireText(section, "section");
        requireText(row, "row");
        if (number < 1) {
            throw new IllegalArgumentException("seat number must be at least 1, was " + number);
        }
    }

    /** A human-readable label, as printed on a ticket. */
    public String label() {
        return "Section %s, row %s, seat %d".formatted(section, row, number);
    }

    private static void requireText(String value, String name) {
        Objects.requireNonNull(value, name + " must not be null");
        if (value.isBlank()) {
            throw new IllegalArgumentException(name + " must not be blank");
        }
    }
}
