package com.bookverse.library.service;

import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@Service
public class FineCalculatorService {
    public long daysOverdue(LocalDate dueOn, LocalDate refDate) {
        if (dueOn == null || refDate == null) return 0;
        return Math.max(0, ChronoUnit.DAYS.between(dueOn, refDate));
    }

    public BigDecimal calculateFine(LocalDate dueOn, LocalDate returnDate, BigDecimal ratePerDay) {
        long days = daysOverdue(dueOn, returnDate);
        if (days <= 0 || ratePerDay == null) return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        return ratePerDay.multiply(BigDecimal.valueOf(days)).setScale(2, RoundingMode.HALF_UP);
    }
}
