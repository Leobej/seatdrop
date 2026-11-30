package io.github.leobej.seatdrop.engine.inventory.states;

import io.github.leobej.seatdrop.engine.inventory.CustomerId;
import io.github.leobej.seatdrop.engine.inventory.HoldId;

import java.time.Instant;
import java.util.Objects;

public final class Held implements SeatState {
    private final HoldId holdId;
    private final CustomerId customer;
    private final Instant expiresAt;

    public Held(HoldId holdId, CustomerId customer, Instant expiresAt) {
        this.holdId = Objects.requireNonNull(holdId);
        this.customer = Objects.requireNonNull(customer);
        this.expiresAt = Objects.requireNonNull(expiresAt);
    }

    public HoldId getHoldId() { return holdId; }
    public CustomerId getCustomer() { return customer; }
    public Instant getExpiresAt() { return expiresAt; }
}
