package io.github.leobej.seatdrop.engine.venue;

import java.math.BigDecimal;
import java.util.*;

public final class Venue {
    private final String venueId;
    private final String name;

    private final Set<SeatId> seats = new LinkedHashSet<>();

    private final Map<String, Section> sections = new LinkedHashMap<>();

    public void addSection(String name, int rank, BigDecimal price) {
        Section section = new Section(name, rank, price);
        if (sections.putIfAbsent(name, section) != null) {
            throw new IllegalArgumentException("Section already exists: " + name);
        }
    }

    public Optional<Section> getSection(String name) {
        return Optional.ofNullable(sections.get(name));
    }

    public List<Section> getSectionsBestFirst() {
        return sections.values().stream()
            .sorted(Comparator.comparingInt(Section::getRank).thenComparing(Section::getName))
            .toList();
    }

    private void requireSection(String name) {
        if (!sections.containsKey(name)) {
            throw new IllegalArgumentException("Unknown section: " + name + " (add it with addSection first)");
        }
    }

    public Venue(String venueId, String name) {
        this.venueId = Objects.requireNonNull(venueId, "venueId");
        this.name = Objects.requireNonNull(name, "name");
    }

    public void addSeat(SeatId seatId) {
        requireSection(seatId.getSection());
        if (!seats.add(seatId)) {
            throw new IllegalArgumentException("Seat already exists: " + seatId.label());
        }
    }

    public void addRow(String section, String row, int seatCount) {
        requireSection(section);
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
