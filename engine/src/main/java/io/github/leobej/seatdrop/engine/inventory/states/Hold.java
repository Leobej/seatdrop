package io.github.leobej.seatdrop.engine.inventory.states;

import io.github.leobej.seatdrop.engine.inventory.CustomerId;
import io.github.leobej.seatdrop.engine.inventory.HoldId;
import io.github.leobej.seatdrop.engine.venue.SeatId;

import java.time.Instant;
import java.util.Objects;
import java.util.Set;

public final class Hold {
    private final HoldId id;
    private final CustomerId customer;
    private final Set<SeatId> seats;
    private final Instant expiresAt;

    public Hold(HoldId id, CustomerId customer, Set<SeatId> seats, Instant expiresAt) {
        this.id = Objects.requireNonNull(id, "id");
        this.customer = Objects.requireNonNull(customer, "customer");
        this.seats = Set.copyOf(seats);
        this.expiresAt = Objects.requireNonNull(expiresAt, "expiresAt");
    }

    public HoldId getId() { return id; }
    public CustomerId getCustomer() { return customer; }
    public Set<SeatId> getSeats() { return seats; }
    public Instant getExpiresAt() { return expiresAt; }
}
