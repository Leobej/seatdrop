package io.github.leobej.seatdrop.engine.inventory;

import java.util.Objects;
import java.util.UUID;

public final class CustomerId {

    private final UUID uuid;
    public CustomerId(UUID uuid) {
        this.uuid = Objects.requireNonNull(uuid, "uuid");
    }

    public UUID getUUID() {
        return uuid;
    }

    public static CustomerId newId() {
        return new CustomerId(UUID.randomUUID());
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof CustomerId other && uuid.equals(other.uuid);
    }

    @Override
    public int hashCode() {
        return uuid.hashCode();
    }
}
