package com.taimoor.expense.dto;

import java.math.BigDecimal;
import java.util.List;

/** Everything the dashboard needs for one month. */
public record MonthlySummaryResponse(
        int year,
        int month,
        BigDecimal totalSpent,
        long expenseCount,
        /** Total divided by the number of days in the month. */
        BigDecimal averagePerDay,
        /** Name of the category with the highest spend, or null when empty. */
        String topCategory,
        List<CategoryBreakdown> byCategory,
        /** One entry per day of the month, zero-filled — chart-ready. */
        List<DailyTotal> dailyTotals) {
}
