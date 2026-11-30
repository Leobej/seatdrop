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
}
