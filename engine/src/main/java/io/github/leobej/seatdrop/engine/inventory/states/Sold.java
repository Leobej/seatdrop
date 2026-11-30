package io.github.leobej.seatdrop.engine.inventory.states;

import io.github.leobej.seatdrop.engine.inventory.CustomerId;
import io.github.leobej.seatdrop.engine.inventory.HoldId;

import java.time.Instant;

public final class Sold implements SeatState {
    private final HoldId holdId;
    private final CustomerId customer;

    public Sold(HoldId holdId, CustomerId customer, Instant expiresAt) {
        this.holdId = holdId;
        this.customer = customer;
    }

    public HoldId getHoldId() { return holdId; }
    public CustomerId getCustomer() { return customer; }
}
