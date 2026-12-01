package io.github.leobej.seatdrop.engine.venue;

import java.math.BigDecimal;
import java.util.Objects;

public final class Section {
    private final String name;
    private final int rank;          // 1 = best
    private final BigDecimal price;

    public Section(String name, int rank, BigDecimal price) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("section name is blank");
        }
        if (rank < 1) {
            throw new IllegalArgumentException("rank must be at least 1, was " + rank);
        }
        Objects.requireNonNull(price, "price");
        if (price.signum() < 0) {
            throw new IllegalArgumentException("price can't be negative, was " + price);
        }
        this.name = name;
        this.rank = rank;
        this.price = price;
    }

    public String getName() { return name; }
    public int getRank() { return rank; }
    public BigDecimal getPrice() { return price; }

    @Override
    public String toString() {
        return "Section[" + name + ", rank " + rank + ", " + price + "]";
    }
}
