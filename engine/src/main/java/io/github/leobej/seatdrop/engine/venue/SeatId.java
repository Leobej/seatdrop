package io.github.leobej.seatdrop.engine.venue;

import java.util.Objects;

/**
 * Identifies one seat in a venue, for example section A, row 12, seat 7.
 *
 * <p>Also an example of this project's conventions: an immutable class that validates its
 * own state, so an invalid {@code SeatId} can never exist.
 */
public final class SeatId {
    private final String section;
    private final String row;
    private final int number;

    public SeatId(String section, String row, int number) {
        requireText(section, "section");
        requireText(row, "row");
        if (number < 1) {
            throw new IllegalArgumentException("seat number must be at least 1, was " + number);
        }
        this.section = section;
        this.row = row;
        this.number = number;
    }

    public String label() {
        return "Section %s, row %s, seat %d".formatted(section, row, number);
    }

    private static void requireText(String value, String name) {
        Objects.requireNonNull(value, name + " must not be null");
        if (value.isBlank()) {
            throw new IllegalArgumentException(name + " must not be blank");
        }
    }
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;                         // same object: no need to compare fields
        return o instanceof SeatId other
            && number== other.number                        // int: compare with ==
            && section.equals(other.section)                // objects: compare with equals
            && row.equals(other.row);
    }

    public String getSection() {
        return section;
    }

    public String getRow() {
        return row;
    }

    public int getNumber() {
        return number;
    }

    public boolean isNextTo(SeatId other){
        return other.section.equals(this.section) && other.row.equals(this.row) && (other.number - 1 == this.number|| other.number + 1  == this.number);
    }
    @Override
    public int hashCode() {
        return Objects.hash(section, row, number);       // the same fields as equals
    }

    @Override
    public String toString() {
        return "SeatId[section=%s, row=%s, number=%d]".formatted(section, row, number);
    }
}
