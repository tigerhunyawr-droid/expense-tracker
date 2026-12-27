package com.taimoor.expense.dto;

import java.math.BigDecimal;
import java.util.UUID;

/** One category's share of a month's spending. */
public record CategoryBreakdown(
        UUID categoryId,
        String categoryName,
        String color,
        BigDecimal total,
        BigDecimal budget,
        /** Percentage of the budget used (0-100+), or null when no budget. */
        BigDecimal percentUsed,
        /** OK, WARNING, EXCEEDED, or NO_BUDGET. */
        String alertLevel,
        long expenseCount) {
}
