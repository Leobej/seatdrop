package io.github.leobej.seatdrop.engine.inventory;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.github.leobej.seatdrop.engine.inventory.states.Available;
import io.github.leobej.seatdrop.engine.inventory.states.Hold;
import io.github.leobej.seatdrop.engine.inventory.states.Held;
import io.github.leobej.seatdrop.engine.inventory.states.Sold;
import io.github.leobej.seatdrop.engine.venue.SeatId;
import io.github.leobej.seatdrop.engine.venue.Venue;
import java.time.Duration;
import java.time.Instant;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class ReleaseAndConfirmTest {

    private static final Duration HOLD_DURATION = Duration.ofMinutes(10);
    private static final int MAX_SEATS_PER_CUSTOMER = 4;

    private final SeatId a1 = new SeatId("A", "1", 1);
    private final SeatId a2 = new SeatId("A", "1", 2);
    private final SeatId a3 = new SeatId("A", "1", 3);

    private final CustomerId ana = CustomerId.newId();
    private final CustomerId mihai = CustomerId.newId();

    private MutableClock clock;
    private EventInventory inventory;

    @BeforeEach
    void setUp() {
        Venue venue = new Venue("v1", "Small Hall");
        venue.addRow("A", "1", 5);
        clock = new MutableClock(Instant.parse("2026-12-01T10:00:00Z"));
        inventory = new EventInventory(venue, clock, MAX_SEATS_PER_CUSTOMER, HOLD_DURATION);
    }

    @Nested
    class Release {

        @Test
        void makesTheHeldSeatsAvailableAgain() {
            Hold hold = inventory.hold(ana, Set.of(a1, a2));

            inventory.release(hold.getId());

            assertThat(inventory.stateOf(a1)).isInstanceOf(Available.class);
            assertThat(inventory.stateOf(a2)).isInstanceOf(Available.class);
        }

        @Test
        void leavesOtherHoldsUntouched() {
            Hold anasHold = inventory.hold(ana, Set.of(a1));
            inventory.hold(mihai, Set.of(a2));

            inventory.release(anasHold.getId());

            assertThat(inventory.stateOf(a2)).isInstanceOf(Held.class);
        }

        @Test
        void releasedSeatsCanBeHeldByAnotherCustomer() {
            Hold hold = inventory.hold(ana, Set.of(a1));
            inventory.release(hold.getId());

            Hold mihaisHold = inventory.hold(mihai, Set.of(a1));

            assertThat(inventory.stateOf(a1)).isInstanceOfSatisfying(Held.class,
                    held -> assertThat(held.getHoldId()).isEqualTo(mihaisHold.getId()));
        }

        @Test
        void doesNotFreeASeatSomeoneElseHeldAfterTheHoldExpired() {
            Hold anasHold = inventory.hold(ana, Set.of(a1));
            clock.advance(Duration.ofMinutes(11));           // Ana's hold has expired
            Hold mihaisHold = inventory.hold(mihai, Set.of(a1));

            inventory.release(anasHold.getId());             // Ana clicks "cancel" too late

            assertThat(inventory.stateOf(a1)).isInstanceOfSatisfying(Held.class,
                    held -> assertThat(held.getHoldId()).isEqualTo(mihaisHold.getId()));
        }

        @Test
        void rejectsAnUnknownHold() {
            assertThatThrownBy(() -> inventory.release(HoldId.newId()))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("Unknown hold");
        }

        @Test
        void aReleasedHoldCannotBeConfirmed() {
            Hold hold = inventory.hold(ana, Set.of(a1));
            inventory.release(hold.getId());

            assertThatThrownBy(() -> inventory.confirm(hold.getId()))
                    .isInstanceOf(IllegalArgumentException.class);
            assertThat(inventory.stateOf(a1)).isInstanceOf(Available.class);
        }
    }

    @Nested
    class Confirm {

        @Test
        void sellsTheHeldSeatsToTheCustomer() {
            Hold hold = inventory.hold(ana, Set.of(a1, a2));

            inventory.confirm(hold.getId());

            assertThat(inventory.stateOf(a1)).isInstanceOfSatisfying(Sold.class,
                    sold -> assertThat(sold.getCustomer()).isEqualTo(ana));
            assertThat(inventory.stateOf(a2)).isInstanceOfSatisfying(Sold.class,
                    sold -> assertThat(sold.getCustomer()).isEqualTo(ana));
        }

        @Test
        void leavesSeatsOutsideTheHoldUntouched() {
            Hold hold = inventory.hold(ana, Set.of(a1));

            inventory.confirm(hold.getId());

            assertThat(inventory.stateOf(a2)).isInstanceOf(Available.class);
        }

        @Test
        void succeedsJustBeforeTheDeadline() {
            Hold hold = inventory.hold(ana, Set.of(a1));
            clock.advance(HOLD_DURATION.minusSeconds(1));

            inventory.confirm(hold.getId());

            assertThat(inventory.stateOf(a1)).isInstanceOf(Sold.class);
        }

        @Test
        void rejectsAHoldExactlyAtItsDeadline() {
            Hold hold = inventory.hold(ana, Set.of(a1));
            clock.advance(HOLD_DURATION);

            assertThatThrownBy(() -> inventory.confirm(hold.getId()))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessageContaining("expired");
            assertThat(inventory.stateOf(a1)).isNotInstanceOf(Sold.class);
        }

        @Test
        void anExpiredHoldCannotBuySeatsSomeoneElseNowHolds() {
            Hold anasHold = inventory.hold(ana, Set.of(a1));
            clock.advance(Duration.ofMinutes(11));
            Hold mihaisHold = inventory.hold(mihai, Set.of(a1));

            assertThatThrownBy(() -> inventory.confirm(anasHold.getId()))
                    .isInstanceOf(IllegalStateException.class);
            assertThat(inventory.stateOf(a1)).isInstanceOfSatisfying(Held.class,
                    held -> assertThat(held.getHoldId()).isEqualTo(mihaisHold.getId()));
        }

        @Test
        void rejectsAnUnknownHold() {
            assertThatThrownBy(() -> inventory.confirm(HoldId.newId()))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("Unknown hold");
        }

        @Test
        void aHoldCannotBeConfirmedTwice() {
            Hold hold = inventory.hold(ana, Set.of(a1));
            inventory.confirm(hold.getId());

            assertThatThrownBy(() -> inventory.confirm(hold.getId()))
                    .isInstanceOf(IllegalArgumentException.class);
        }

        @Test
        void soldSeatsCannotBeHeldAgain() {
            Hold hold = inventory.hold(ana, Set.of(a1));
            inventory.confirm(hold.getId());

            assertThatThrownBy(() -> inventory.hold(mihai, Set.of(a1)))
                    .isInstanceOf(IllegalStateException.class);
        }

        @Test
        void soldSeatsStillCountTowardTheCustomerLimit() {
            Hold hold = inventory.hold(ana, Set.of(a1, a2, a3));
            inventory.confirm(hold.getId());

            SeatId a4 = new SeatId("A", "1", 4);
            SeatId a5 = new SeatId("A", "1", 5);
            assertThatThrownBy(() -> inventory.hold(ana, Set.of(a4, a5)))   // 3 bought + 2 = 5 > 4
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessageContaining("limit");
        }
    }
}
