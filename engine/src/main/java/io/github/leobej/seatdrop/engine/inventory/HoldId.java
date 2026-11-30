package io.github.leobej.seatdrop.engine.inventory;

import java.util.Objects;
import java.util.UUID;

public final class HoldId {
    private final UUID value;

    public HoldId(UUID value) {
        this.value = Objects.requireNonNull(value, "value");
    }

    public static HoldId of(UUID value) {
        return new HoldId(value);
    }

    public static HoldId newId() {
        return new HoldId(UUID.randomUUID());
    }

    public UUID value() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof HoldId other && value.equals(other.value);
    }

    @Override
    public int hashCode() {
        return value.hashCode();
    }
}
