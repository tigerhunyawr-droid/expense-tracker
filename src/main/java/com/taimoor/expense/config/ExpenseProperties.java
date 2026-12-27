package com.taimoor.expense.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * All service settings, bound from {@code expense.*} properties.
 * Secrets always come from the environment — never from a committed file.
 */
@ConfigurationProperties(prefix = "expense")
public record ExpenseProperties(
        /** Budget alert settings. */
        Budget budget,
        /** Per-IP rate limit on expense writes. */
        RateLimit rateLimit,
        /** Seed the default categories on first start. */
        boolean seedDefaultCategories) {

    public ExpenseProperties {
        if (budget == null) {
            budget = new Budget(80);
        }
        if (rateLimit == null) {
            rateLimit = new RateLimit(100, true);
        }
    }

    public record Budget(int warningPercent) {
        public Budget {
            if (warningPercent < 1 || warningPercent > 100) {
                throw new IllegalArgumentException(
                        "expense.budget.warning-percent must be between 1 and 100");
            }
        }
    }

    public record RateLimit(int perMinute, boolean enabled) {
        public RateLimit {
            if (perMinute < 1) {
                throw new IllegalArgumentException(
                        "expense.rate-limit.per-minute must be at least 1");
            }
        }
    }
}
