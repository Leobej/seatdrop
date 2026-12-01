package io.github.leobej.seatdrop.engine.inventory.states;

import io.github.leobej.seatdrop.engine.inventory.CustomerId;
import io.github.leobej.seatdrop.engine.inventory.EventInventory;
import io.github.leobej.seatdrop.engine.inventory.MutableClock;
import io.github.leobej.seatdrop.engine.venue.SeatId;
import io.github.leobej.seatdrop.engine.venue.Venue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;

class HoldTest {

    private static final Duration HOLD_DURATION = Duration.ofMinutes(10);

    private final SeatId a1 = new SeatId("A", "1", 1);
    private final SeatId a2 = new SeatId("A", "1", 2);
    private final CustomerId ana = CustomerId.newId();

    private Venue venue;
    private MutableClock clock;
    private EventInventory inventory;

    @BeforeEach
    void setUp() {
        venue = new Venue("v1", "Small Hall");
        venue.addSection("A", 1, new BigDecimal("200"));
        venue.addRow("A", "1", 5);
        venue.addRow("A", "2", 5);
        clock = new MutableClock(Instant.parse("2026-12-01T10:00:00Z"));
        inventory = new EventInventory(venue, clock, 4, HOLD_DURATION);
    }

    @Test
    void everySeatOfANewEventStartsAvailable() {
        for (SeatId seat : venue.getSeats()) {
            assertThat(inventory.stateOf(seat)).isInstanceOf(Available.class);
        }
    }

    @Test
    void aNewHoldMarksItsSeatsHeldForThatCustomerUntilTheDeadline() {
        Hold hold = inventory.hold(ana, Set.of(a1, a2));

        assertThat(hold.getCustomer()).isEqualTo(ana);
        assertThat(hold.getSeats()).containsExactlyInAnyOrder(a1, a2);
        assertThat(hold.getExpiresAt()).isEqualTo(Instant.parse("2026-12-01T10:10:00Z"));

        for (SeatId seat : Set.of(a1, a2)) {
            assertThat(inventory.stateOf(seat)).isInstanceOfSatisfying(Held.class, held -> {
                assertThat(held.getHoldId()).isEqualTo(hold.getId());
                assertThat(held.getCustomer()).isEqualTo(ana);
                assertThat(held.getExpiresAt()).isEqualTo(hold.getExpiresAt());
            });
        }
    }

    @Test
    void aHoldIsStillHeldOneSecondBeforeItsDeadline() {
        inventory.hold(ana, Set.of(a1));
        clock.advance(HOLD_DURATION.minusSeconds(1));

        assertThat(inventory.stateOf(a1)).isInstanceOf(Held.class);
    }

    @Test
    void anExpiredHoldsSeatsReadAsAvailable() {
        inventory.hold(ana, Set.of(a1));
        clock.advance(HOLD_DURATION);

        assertThat(inventory.stateOf(a1)).isInstanceOf(Available.class);
    }

    @Test
    void askingAboutAnUnknownSeatIsRejected() {
        assertThatThrownBy(() -> inventory.stateOf(new SeatId("Z", "9", 9)))
            .isInstanceOf(IllegalArgumentException.class);
    }
}
