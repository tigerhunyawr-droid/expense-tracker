package com.taimoor.expense.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * A spending category, for example Food, Transport, or Study.
 *
 * <p>Each category optionally carries a monthly budget. {@code null} means
 * "no budget set" — the category is tracked but never raises a budget
 * alert. Budgets are monthly: the same limit applies to every month, and
 * spending is compared against it month by month.
 */
@Entity
@Table(name = "categories",
        uniqueConstraints = @UniqueConstraint(name = "uk_category_name", columnNames = "name"))
public class Category {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, length = 100)
    private String name;

    /** Display colour for the dashboard charts, as a CSS hex string. */
    @Column(nullable = false, length = 7)
    private String color;

    /** Short label used by the frontend (for example "food", "bus"). */
    @Column(nullable = false, length = 50)
    private String icon;

    /** Monthly budget in the account currency, or null for no budget. */
    @Column(name = "monthly_budget", precision = 12, scale = 2)
    private BigDecimal monthlyBudget;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    protected Category() {
    }

    public Category(String name, String color, String icon, BigDecimal monthlyBudget) {
        this.name = name;
        this.color = color;
        this.icon = icon;
        this.monthlyBudget = monthlyBudget;
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public String getIcon() {
        return icon;
    }

    public void setIcon(String icon) {
        this.icon = icon;
    }

    public BigDecimal getMonthlyBudget() {
        return monthlyBudget;
    }

    public void setMonthlyBudget(BigDecimal monthlyBudget) {
        this.monthlyBudget = monthlyBudget;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
