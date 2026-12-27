package com.taimoor.expense;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

/**
 * Expense Tracker — Day 6 of the 30-day portfolio challenge.
 *
 * <p>A categorized expense tracker for students: record what you spend,
 * see where the month's money went, get warned before a category's budget
 * runs out, and export everything as CSV.
 */
@SpringBootApplication
@ConfigurationPropertiesScan
public class ExpenseApplication {

    public static void main(String[] args) {
        SpringApplication.run(ExpenseApplication.class, args);
    }
}
