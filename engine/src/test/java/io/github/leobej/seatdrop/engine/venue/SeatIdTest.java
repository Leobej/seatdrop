package io.github.leobej.seatdrop.engine.venue;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SeatIdTest {

    @Test
    void seatIdsWithTheSameValuesAreEqual() {
        var first = new SeatId("A", "12", 7);
        var second = new SeatId("A", "12", 7);

        assertThat(first).isEqualTo(second).hasSameHashCodeAs(second);
    }

    @Test
    void labelReadsLikeATicket() {
        var seat = new SeatId("A", "12", 7);

        assertThat(seat.label()).isEqualTo("Section A, row 12, seat 7");
    }

    @Test
    void rejectsSeatNumbersBelowOne() {
        assertThatThrownBy(() -> new SeatId("A", "12", 0))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("seat number");
    }

    @Test
    void rejectsABlankSection() {
        assertThatThrownBy(() -> new SeatId(" ", "12", 7))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("section");
    }

    @Test
    void aSeatIsNextToTheFollowingSeat() {
        assertThat(new SeatId("A", "1", 7).isNextTo(new SeatId("A", "1", 8))).isTrue();
    }

    @Test
    void aSeatIsNextToThePreviousSeat() {
        assertThat(new SeatId("A", "1", 8).isNextTo(new SeatId("A", "1", 7))).isTrue();
    }

    @Test
    void seatsTwoApartAreNotNextToEachOther() {
        assertThat(new SeatId("A", "1", 7).isNextTo(new SeatId("A", "1", 9))).isFalse();
    }

    @Test
    void theSameNumberInAnotherRowIsNotNextTo() {
        assertThat(new SeatId("A", "1", 7).isNextTo(new SeatId("A", "2", 8))).isFalse();
    }

    @Test
    void seatsInDifferentSectionsAreNotNextToEachOther() {
        assertThat(new SeatId("Orchestra-Left", "1", 6).isNextTo(new SeatId("Orchestra-Center", "1", 7))).isFalse();
    }

    @Test
    void aSeatIsNotNextToItself() {
        var seat = new SeatId("A", "1", 7);
        assertThat(seat.isNextTo(seat)).isFalse();
    }
}
