package com.taimoor.expense.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

/** Request body for creating or replacing a category. */
public record CategoryRequest(
        @NotBlank(message = "name is required")
        @Size(max = 100, message = "name must be at most 100 characters")
        String name,

        @NotBlank(message = "color is required")
        @Pattern(regexp = "^#[0-9a-fA-F]{6}$",
                message = "color must be a hex colour such as #e76f51")
        String color,

        @NotBlank(message = "icon is required")
        @Size(max = 50, message = "icon must be at most 50 characters")
        String icon,

        @PositiveOrZero(message = "monthlyBudget must be zero or greater")
        BigDecimal monthlyBudget) {
}
