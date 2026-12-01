package io.github.leobej.seatdrop.engine.venue;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;

class SectionTest {

    @Test
    void rejectsARankBelowOne() {
        assertThatThrownBy(() -> new Section("A", 0, new BigDecimal("100")))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("rank");
    }

    @Test
    void rejectsANegativePrice() {
        assertThatThrownBy(() -> new Section("A", 1, new BigDecimal("-1")))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("price");
    }

    @Test
    void allowsAFreeSection() {
        assertThat(new Section("A", 1, BigDecimal.ZERO).getPrice()).isEqualByComparingTo("0");
    }

    @Test
    void rejectsABlankName() {
        assertThatThrownBy(() -> new Section(" ", 1, new BigDecimal("100")))
            .isInstanceOf(IllegalArgumentException.class);
    }
}
