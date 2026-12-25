package com.bookverse.library;

import com.bookverse.library.service.FineCalculatorService;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.time.LocalDate;
import static org.assertj.core.api.Assertions.assertThat;

class FineCalculatorServiceTest {
    private final FineCalculatorService calc = new FineCalculatorService();

    @Test
    void returnsZeroWhenOnTimeOrEarly() {
        LocalDate due = LocalDate.of(2026, 12, 10);
        assertThat(calc.calculateFine(due, due, new BigDecimal("2.00"))).isEqualByComparingTo("0.00");
        assertThat(calc.calculateFine(due, due.minusDays(2), new BigDecimal("2.00"))).isEqualByComparingTo("0.00");
    }

    @Test
    void calculatesCorrectFineForOverdueDays() {
        LocalDate due = LocalDate.of(2026, 12, 1);
        assertThat(calc.calculateFine(due, LocalDate.of(2026, 12, 6), new BigDecimal("2.00"))).isEqualByComparingTo("10.00");
        assertThat(calc.daysOverdue(due, LocalDate.of(2026, 12, 6))).isEqualTo(5);
    }
}
