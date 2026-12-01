package io.github.leobej.seatdrop.engine.inventory;

import io.github.leobej.seatdrop.engine.inventory.states.Available;
import io.github.leobej.seatdrop.engine.venue.SeatId;
import io.github.leobej.seatdrop.engine.venue.Venue;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class EventInventoryTest {

    @Test
    void aHoldIsAllOrNothing() {
        Venue venue = new Venue("venueID", "name");
        venue.addSection("A", 1, new BigDecimal("200"));
        venue.addRow("A", "1", 3);
        Clock clock = Clock.fixed(Instant.parse("2026-12-01T10:00:00Z"), ZoneOffset.UTC);
        Duration duration = Duration.of(10, ChronoUnit.MINUTES);
        EventInventory inventory = new EventInventory(venue, clock,10, duration );
        var a1 = new SeatId("A", "1", 1);
        var a2 = new SeatId("A", "1", 2);
        var a3 = new SeatId("A", "1", 3);

        CustomerId ana = CustomerId.newId();
        inventory.hold(ana, Set.of(a2));

        CustomerId mihai = CustomerId.newId();
        assertThatThrownBy(() -> inventory.hold(mihai, Set.of(a1, a2, a3)))
            .isInstanceOf(IllegalStateException.class);

        assertThat(inventory.stateOf(a1)).isInstanceOf(Available.class);
        assertThat(inventory.stateOf(a3)).isInstanceOf(Available.class);
    }
}
