package io.github.leobej.seatdrop.engine.inventory.states;

import io.github.leobej.seatdrop.engine.inventory.CustomerId;
import io.github.leobej.seatdrop.engine.inventory.HoldId;

import java.time.Instant;

public final class Held implements SeatState {
    private final HoldId holdId;
    private final CustomerId customer;
    private final Instant expiresAt;

    public Held(HoldId holdId, CustomerId customer, Instant expiresAt) {
        this.holdId = holdId;
        this.customer = customer;
        this.expiresAt = expiresAt;
    }

    public HoldId getHoldId() { return holdId; }
    public CustomerId getCustomer() { return customer; }
    public Instant getExpiresAt() { return expiresAt; }
}
