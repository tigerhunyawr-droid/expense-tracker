package com.taimoor.expense.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Total spent on one day — one point of the monthly chart. */
public record DailyTotal(LocalDate date, BigDecimal total) {
}
