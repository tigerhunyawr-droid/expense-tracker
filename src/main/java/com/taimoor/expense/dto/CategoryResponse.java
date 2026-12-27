package com.taimoor.expense.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/** A category as returned by the API. */
public record CategoryResponse(
        UUID id,
        String name,
        String color,
        String icon,
        BigDecimal monthlyBudget,
        Instant createdAt) {
}
