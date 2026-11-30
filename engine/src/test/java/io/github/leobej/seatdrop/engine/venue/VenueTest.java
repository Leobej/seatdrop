package io.github.leobej.seatdrop.engine.venue;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

public class VenueTest {
    @Test
    void addedSeatBelongsToTheVenue() {

        Venue venue = new Venue("VenueId","name");
        SeatId seatId = new SeatId("section","12",23);
        venue.addSeat(seatId);
        assertThat(venue.getSeats()).containsExactly(seatId);
    }

    void rejectsADuplicateSeat() {

        Venue venue = new Venue("VenueId","name");
        SeatId seatId = new SeatId("section","12",23);
        venue.addSeat(seatId);

        assertThat(venue.getSeats()).containsExactly(seatId);
        assertThatThrownBy(() -> venue.addSeat(new SeatId("section","12",23)));
    }
}
