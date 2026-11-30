package io.github.leobej.seatdrop.engine.venue;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class VenueTest {

    @Test
    void addedSeatBelongsToTheVenue() {

        Venue venue = new Venue("VenueId","name");
        SeatId seatId = new SeatId("section","12",23);
        venue.addSeat(seatId);
        assertThat(venue.getSeats()).containsExactly(seatId);
    }
    @Test
    void rejectsADuplicateSeat() {
        Venue venue = new Venue("VenueId","name");
        var seat = new SeatId("A", "12", 7);
        venue.addSeat(seat);
        assertThatThrownBy(() -> venue.addSeat(new SeatId("A", "12", 7)))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("already exists");
    }

    @Test
    void capacityCountsSeatsInAllRows() {
        Venue venue = new Venue("VenueId","name");

        venue.addRow("A", "1", 6);
        venue.addRow("A", "2", 8);

        assertThat(venue.getCapacity()).isEqualTo(14);
    }

    @Test
    void rejectsARowWithNoSeats() {
        var venue = new Venue("v1", "Arena");

        assertThatThrownBy(() -> venue.addRow("A", "1", 0))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("seat count");
    }

    @Test
    void checkAlreadyAddedRow(){
        Venue venue = new Venue("VenueId","name");
        venue.addSeat(new SeatId("A", "1", 3));
        assertThatThrownBy(() -> venue.addRow("A", "1", 5)).isInstanceOf(IllegalArgumentException.class);
        assertThat(venue.getCapacity()).isEqualTo(1);
    }

    @Test
    void addRowNumbersSeatsFromOneInOrder() {
        var venue = new Venue("v1", "Arena");

        venue.addRow("A", "1", 3);

        assertThat(venue.getSeats()).containsExactly(
            new SeatId("A", "1", 1),
            new SeatId("A", "1", 2),
            new SeatId("A", "1", 3));
    }

    @Test
    void rejectsARowThatOverlapsAnExistingSeat() {
        var venue = new Venue("v1", "Arena");
        venue.addSeat(new SeatId("A", "1", 3));

        assertThatThrownBy(() -> venue.addRow("A", "1", 5))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("Section A, row 1, seat 3");
    }

    @Test
    void aRejectedRowAddsNoSeats() {
        var venue = new Venue("v1", "Arena");
        venue.addSeat(new SeatId("A", "1", 3));

        try {
            venue.addRow("A", "1", 5);
        } catch (IllegalArgumentException expected) {
        }

        assertThat(venue.getCapacity()).isEqualTo(1);
    }
}
