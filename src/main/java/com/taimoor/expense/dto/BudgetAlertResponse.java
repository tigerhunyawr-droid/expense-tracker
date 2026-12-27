package com.taimoor.expense.dto;

import java.math.BigDecimal;
import java.util.UUID;

/** One budget alert: how a category stands against its monthly budget. */
public record BudgetAlertResponse(
        UUID categoryId,
        String categoryName,
        BigDecimal budget,
        BigDecimal spent,
        /** Amount left before the budget is hit; negative when exceeded. */
        BigDecimal remaining,
        /** Percentage of the budget used. */
        BigDecimal percentUsed,
        /** OK, WARNING, or EXCEEDED. */
        String level,
        String message) {
}
