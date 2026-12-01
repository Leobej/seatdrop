package io.github.leobej.seatdrop.engine.venue;

import java.util.*;

public final class Venue {
    private final String venueId;
    private final String name;

    private final Set<SeatId> seats = new LinkedHashSet<>();

    public static class Builder{
        private String venueId;
    }

    public Venue(String venueId, String name) {
        this.venueId = Objects.requireNonNull(venueId, "venueId");
        this.name = Objects.requireNonNull(name, "name");
    }

    public void addSeat(SeatId seatId) {
        if (!seats.add(seatId)) {
            throw new IllegalArgumentException("Seat already exists: " + seatId.label());
        }
    }

    public void addRow(String section, String row, int seatCount) {
        if (seatCount < 1) {
            throw new IllegalArgumentException("seat count must be at least 1, was " + seatCount);
        }
        List<SeatId> newSeats = new ArrayList<>();
        for (int number = 1; number <= seatCount; number++) {
            SeatId seatId = new SeatId(section, row, number);
            if (seats.contains(seatId)) {
                throw new IllegalArgumentException("Seat already exists: " + seatId.label());
            }
            newSeats.add(seatId);
        }
        seats.addAll(newSeats);
    }

    public Set<SeatId> getSeats() {
        return Collections.unmodifiableSet(seats);
    }

    public String getVenueId() {
        return venueId;
    }

    public String getName() {
        return name;
    }

    public int getCapacity() {
        return seats.size();
    }
}
