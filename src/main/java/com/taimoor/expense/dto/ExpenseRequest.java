package com.taimoor.expense.dto;

import com.taimoor.expense.model.PaymentMethod;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

/** Request body for creating or replacing an expense. */
public record ExpenseRequest(
        @NotNull(message = "amount is required")
        @DecimalMin(value = "0.01", message = "amount must be greater than zero")
        BigDecimal amount,

        @NotBlank(message = "description is required")
        @Size(max = 200, message = "description must be at most 200 characters")
        String description,

        @NotNull(message = "date is required")
        @PastOrPresent(message = "date must not be in the future")
        LocalDate date,

        @NotNull(message = "categoryId is required")
        UUID categoryId,

        @NotNull(message = "paymentMethod is required")
        PaymentMethod paymentMethod,

        @Size(max = 500, message = "notes must be at most 500 characters")
        String notes) {
}
