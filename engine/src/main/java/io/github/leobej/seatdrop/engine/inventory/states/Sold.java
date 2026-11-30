package io.github.leobej.seatdrop.engine.inventory.states;

import io.github.leobej.seatdrop.engine.inventory.CustomerId;
import io.github.leobej.seatdrop.engine.inventory.HoldId;

import java.time.Instant;
import java.util.Objects;

public final class Sold implements SeatState {
    private final HoldId holdId;
    private final CustomerId customer;

    public Sold(HoldId holdId, CustomerId customer) {
        this.holdId = Objects.requireNonNull(holdId);
        this.customer = Objects.requireNonNull(customer);
    }

    public HoldId getHoldId() { return holdId; }
    public CustomerId getCustomer() { return customer; }
}
