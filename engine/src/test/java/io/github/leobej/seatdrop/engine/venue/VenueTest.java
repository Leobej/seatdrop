package io.github.leobej.seatdrop.engine.venue;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class VenueTest {

    @Test
    void addedSeatBelongsToTheVenue() {

        Venue venue = new Venue("VenueId","name");
        venue.addSection("section", 1, new BigDecimal("200"));
        SeatId seatId = new SeatId("section","12",23);
        venue.addSeat(seatId);
        assertThat(venue.getSeats()).containsExactly(seatId);
    }
    @Test
    void rejectsADuplicateSeat() {
        Venue venue = new Venue("VenueId","name");
        venue.addSection("A", 1, new BigDecimal("200"));
        var seat = new SeatId("A", "12", 7);
        venue.addSeat(seat);
        assertThatThrownBy(() -> venue.addSeat(new SeatId("A", "12", 7)))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("already exists");
    }

    @Test
    void capacityCountsSeatsInAllRows() {
        Venue venue = new Venue("VenueId","name");
        venue.addSection("A", 1, new BigDecimal("200"));

        venue.addRow("A", "1", 6);
        venue.addRow("A", "2", 8);

        assertThat(venue.getCapacity()).isEqualTo(14);
    }

    @Test
    void rejectsARowWithNoSeats() {
        var venue = new Venue("v1", "Arena");
        venue.addSection("A", 1, new BigDecimal("200"));

        assertThatThrownBy(() -> venue.addRow("A", "1", 0))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("seat count");
    }

    @Test
    void checkAlreadyAddedRow(){
        Venue venue = new Venue("VenueId","name");
        venue.addSection("A", 1, new BigDecimal("200"));
        venue.addSeat(new SeatId("A", "1", 3));
        assertThatThrownBy(() -> venue.addRow("A", "1", 5)).isInstanceOf(IllegalArgumentException.class);
        assertThat(venue.getCapacity()).isEqualTo(1);
    }

    @Test
    void addRowNumbersSeatsFromOneInOrder() {
        var venue = new Venue("v1", "Arena");
        venue.addSection("A", 1, new BigDecimal("200"));

        venue.addRow("A", "1", 3);

        assertThat(venue.getSeats()).containsExactly(
            new SeatId("A", "1", 1),
            new SeatId("A", "1", 2),
            new SeatId("A", "1", 3));
    }

    @Test
    void rejectsARowThatOverlapsAnExistingSeat() {
        var venue = new Venue("v1", "Arena");
        venue.addSection("A", 1, new BigDecimal("200"));
        venue.addSeat(new SeatId("A", "1", 3));

        assertThatThrownBy(() -> venue.addRow("A", "1", 5))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("Section A, row 1, seat 3");
    }

    @Test
    void aRejectedRowAddsNoSeats() {
        var venue = new Venue("v1", "Arena");
        venue.addSection("A", 1, new BigDecimal("200"));
        venue.addSeat(new SeatId("A", "1", 3));

        try {
            venue.addRow("A", "1", 5);
        } catch (IllegalArgumentException expected) {
        }

        assertThat(venue.getCapacity()).isEqualTo(1);
    }

    @Test
    void aRowCanBeAddedToAnExistingSection() {
        Venue venue = new Venue("v1", "Hall");
        venue.addSection("A", 1, new BigDecimal("200"));

        venue.addRow("A", "1", 5);

        assertThat(venue.getCapacity()).isEqualTo(5);
    }

    @Test
    void rejectsARowInAnUnknownSection() {
        Venue venue = new Venue("v1", "Hall");

        assertThatThrownBy(() -> venue.addRow("A", "1", 5))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("Unknown section");
    }

    @Test
    void rejectsADuplicateSectionName() {
        Venue venue = new Venue("v1", "Hall");
        venue.addSection("A", 1, new BigDecimal("200"));

        assertThatThrownBy(() -> venue.addSection("A", 2, new BigDecimal("100")))
            .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void sectionsAreListedBestRankFirstThenByName() {
        Venue venue = new Venue("v1", "Hall");
        venue.addSection("C", 2, new BigDecimal("100"));
        venue.addSection("B", 1, new BigDecimal("200"));
        venue.addSection("A", 2, new BigDecimal("100"));

        assertThat(venue.getSectionsBestFirst())
            .extracting(Section::getName)
            .containsExactly("B", "A", "C");
    }

    @Test
    void findsASectionByName() {
        Venue venue = new Venue("v1", "Hall");
        venue.addSection("A", 1, new BigDecimal("200"));

        assertThat(venue.getSection("A")).hasValueSatisfying(section ->
            assertThat(section.getPrice()).isEqualByComparingTo("200"));
        assertThat(venue.getSection("Z")).isEmpty();
    }
}
