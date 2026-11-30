package io.github.leobej.seatdrop.engine.inventory;

import java.util.Objects;
import java.util.UUID;

public final class HoldId {
    private final UUID uuid;

    public HoldId(UUID value) {
        this.uuid = Objects.requireNonNull(value, "value");
    }

    public static HoldId of(UUID value) {
        return new HoldId(value);
    }

    public static HoldId newId() {
        return new HoldId(UUID.randomUUID());
    }

    public UUID value() {
        return uuid;
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof HoldId other && uuid.equals(other.uuid);
    }

    @Override
    public int hashCode() {
        return uuid.hashCode();
    }
}
