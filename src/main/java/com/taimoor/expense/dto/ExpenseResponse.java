package com.taimoor.expense.dto;

import com.taimoor.expense.model.PaymentMethod;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

/** An expense as returned by the API. */
public record ExpenseResponse(
        UUID id,
        BigDecimal amount,
        String description,
        LocalDate date,
        UUID categoryId,
        String categoryName,
        PaymentMethod paymentMethod,
        String notes,
        Instant createdAt,
        Instant updatedAt) {
}
