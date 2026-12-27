package com.taimoor.expense.service;

import com.taimoor.expense.config.ExpenseProperties;
import com.taimoor.expense.dto.BudgetAlertResponse;
import com.taimoor.expense.dto.CategoryBreakdown;
import com.taimoor.expense.dto.DailyTotal;
import com.taimoor.expense.dto.MonthlySummaryResponse;
import com.taimoor.expense.model.Category;
import com.taimoor.expense.repository.CategoryRepository;
import com.taimoor.expense.repository.ExpenseRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Monthly summaries and budget alerts — the read side the dashboard charts
 * are built from.
 *
 * <p>All money math happens here, in {@link BigDecimal}, so the totals the
 * dashboard shows always agree with the totals the database holds.
 * Percentages are rounded to two decimals. A category is WARNING once it
 * has used {@code expense.budget.warning-percent}% (default 80%) of its
 * budget, and EXCEEDED at 100% or more. Categories without a budget are
 * never alerted on.
 */
@Service
@Transactional(readOnly = true)
public class SummaryService {

    /** Alert levels, shared with the DTOs and the frontend. */
    public static final String LEVEL_OK = "OK";
    public static final String LEVEL_WARNING = "WARNING";
    public static final String LEVEL_EXCEEDED = "EXCEEDED";
    public static final String LEVEL_NO_BUDGET = "NO_BUDGET";

    private final ExpenseRepository expenseRepository;
    private final CategoryRepository categoryRepository;
    private final ExpenseProperties properties;

    public SummaryService(ExpenseRepository expenseRepository,
                          CategoryRepository categoryRepository,
                          ExpenseProperties properties) {
        this.expenseRepository = expenseRepository;
        this.categoryRepository = categoryRepository;
        this.properties = properties;
    }

    public MonthlySummaryResponse monthlySummary(int year, int month) {
        YearMonth yearMonth = YearMonth.of(year, month);
        LocalDate from = yearMonth.atDay(1);
        LocalDate to = yearMonth.atEndOfMonth();

        BigDecimal total = expenseRepository.sumBetween(from, to);
        long count = expenseRepository.countByDateBetween(from, to);
        BigDecimal averagePerDay = count == 0 ? BigDecimal.ZERO.setScale(2)
                : total.divide(BigDecimal.valueOf(yearMonth.lengthOfMonth()), 2, RoundingMode.HALF_UP);

        List<Category> categories = categoryRepository.findAll();
        Map<UUID, BigDecimal> totalsByCategory = new HashMap<>();
        expenseRepository.sumByCategoryBetween(from, to)
                .forEach(row -> totalsByCategory.put((UUID) row[0], (BigDecimal) row[1]));

        Map<UUID, Long> countsByCategory = new HashMap<>();
        expenseRepository.findByDateBetweenOrderByDateAsc(from, to)
                .forEach(e -> countsByCategory.merge(e.getCategory().getId(), 1L, Long::sum));

        List<CategoryBreakdown> breakdowns = new ArrayList<>();
        for (Category category : categories) {
            BigDecimal spent = totalsByCategory.getOrDefault(category.getId(), BigDecimal.ZERO);
            BigDecimal budget = category.getMonthlyBudget();
            BigDecimal percentUsed = percentUsed(spent, budget);
            breakdowns.add(new CategoryBreakdown(
                    category.getId(), category.getName(), category.getColor(),
                    spent.setScale(2, RoundingMode.HALF_UP), budget, percentUsed,
                    alertLevel(spent, budget),
                    countsByCategory.getOrDefault(category.getId(), 0L)));
        }
        breakdowns.sort(Comparator.comparing(CategoryBreakdown::total).reversed());

        String topCategory = breakdowns.stream()
                .filter(b -> b.total().compareTo(BigDecimal.ZERO) > 0)
                .findFirst()
                .map(CategoryBreakdown::categoryName)
                .orElse(null);

        Map<LocalDate, BigDecimal> totalsByDay = new HashMap<>();
        expenseRepository.sumByDayBetween(from, to)
                .forEach(row -> totalsByDay.put((LocalDate) row[0], (BigDecimal) row[1]));
        List<DailyTotal> dailyTotals = new ArrayList<>();
        for (LocalDate day = from; !day.isAfter(to); day = day.plusDays(1)) {
            dailyTotals.add(new DailyTotal(day,
                    totalsByDay.getOrDefault(day, BigDecimal.ZERO)
                            .setScale(2, RoundingMode.HALF_UP)));
        }

        return new MonthlySummaryResponse(year, month,
                total.setScale(2, RoundingMode.HALF_UP), count, averagePerDay,
                topCategory, breakdowns, dailyTotals);
    }

    /** Budget alerts for every category that has a budget, worst first. */
    public List<BudgetAlertResponse> budgetAlerts(int year, int month) {
        YearMonth yearMonth = YearMonth.of(year, month);
        LocalDate from = yearMonth.atDay(1);
        LocalDate to = yearMonth.atEndOfMonth();

        List<BudgetAlertResponse> alerts = new ArrayList<>();
        for (Category category : categoryRepository.findAll()) {
            BigDecimal budget = category.getMonthlyBudget();
            if (budget == null) {
                continue;
            }
            BigDecimal spent = expenseRepository
                    .sumByCategoryBetween(category.getId(), from, to)
                    .setScale(2, RoundingMode.HALF_UP);
            BigDecimal percentUsed = percentUsed(spent, budget);
            String level = alertLevel(spent, budget);
            String message = switch (level) {
                case LEVEL_EXCEEDED -> "Budget exceeded for " + category.getName()
                        + ": spent " + spent + " of " + budget + ".";
                case LEVEL_WARNING -> "Almost at budget for " + category.getName()
                        + ": spent " + spent + " of " + budget
                        + " (" + percentUsed + "% used).";
                default -> "Within budget for " + category.getName()
                        + ": spent " + spent + " of " + budget + ".";
            };
            alerts.add(new BudgetAlertResponse(
                    category.getId(), category.getName(), budget, spent,
                    budget.subtract(spent).setScale(2, RoundingMode.HALF_UP),
                    percentUsed, level, message));
        }
        alerts.sort(Comparator.comparing(BudgetAlertResponse::percentUsed).reversed());
        return alerts;
    }

    private BigDecimal percentUsed(BigDecimal spent, BigDecimal budget) {
        if (budget == null || budget.compareTo(BigDecimal.ZERO) == 0) {
            return null;
        }
        return spent.multiply(BigDecimal.valueOf(100))
                .divide(budget, 2, RoundingMode.HALF_UP);
    }

    private String alertLevel(BigDecimal spent, BigDecimal budget) {
        if (budget == null) {
            return LEVEL_NO_BUDGET;
        }
        BigDecimal percentUsed = percentUsed(spent, budget);
        if (percentUsed.compareTo(BigDecimal.valueOf(100)) >= 0) {
            return LEVEL_EXCEEDED;
        }
        if (percentUsed.compareTo(BigDecimal.valueOf(properties.budget().warningPercent())) >= 0) {
            return LEVEL_WARNING;
        }
        return LEVEL_OK;
    }
}
