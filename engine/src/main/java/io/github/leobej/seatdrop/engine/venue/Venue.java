package io.github.leobej.seatdrop.engine.venue;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;

public final class Venue {
    private final String venueId;
    private final String name;

    private final Set<SeatId> seats = new LinkedHashSet<>();

    public Venue(String venueId, String name) {
        this.venueId = Objects.requireNonNull(venueId, "venueId");
        this.name = Objects.requireNonNull(name, "name");
    }

    public void addSeat(SeatId seatId) {
        if (!seats.add(seatId)) {
            throw new IllegalArgumentException("Seat already exists: " + seatId.label());
        }
    }

    public Set<SeatId> getSeats() {
        return Collections.unmodifiableSet(seats);
    }
}
