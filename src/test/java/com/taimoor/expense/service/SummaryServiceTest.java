package com.taimoor.expense.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.taimoor.expense.dto.BudgetAlertResponse;
import com.taimoor.expense.dto.CategoryRequest;
import com.taimoor.expense.dto.CategoryResponse;
import com.taimoor.expense.dto.ExpenseRequest;
import com.taimoor.expense.dto.MonthlySummaryResponse;
import com.taimoor.expense.model.PaymentMethod;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@Transactional
class SummaryServiceTest {

    @Autowired
    private SummaryService summaryService;

    @Autowired
    private CategoryService categoryService;

    @Autowired
    private ExpenseService expenseService;

    private CategoryResponse category(String name, String budget) {
        return categoryService.createCategory(new CategoryRequest(name, "#123456", "other",
                budget == null ? null : new BigDecimal(budget)));
    }

    private void expense(CategoryResponse category, String amount, int day) {
        expenseService.createExpense(new ExpenseRequest(new BigDecimal(amount), "Spend",
                LocalDate.of(2026, 12, day), category.id(), PaymentMethod.CASH, null));
    }

    @Test
    void emptyMonthHasZeroTotalsAndZeroFilledDays() {
        MonthlySummaryResponse summary = summaryService.monthlySummary(2026, 12);
        assertThat(summary.totalSpent()).isEqualByComparingTo("0");
        assertThat(summary.expenseCount()).isZero();
        assertThat(summary.topCategory()).isNull();
        assertThat(summary.dailyTotals()).hasSize(31);
        assertThat(summary.dailyTotals())
                .allMatch(d -> d.total().compareTo(BigDecimal.ZERO) == 0);
        assertThat(summary.averagePerDay()).isEqualByComparingTo("0.00");
    }

    @Test
    void monthlySummaryTotalsBreakdownAndDailyTotals() {
        CategoryResponse food = category("Food", "1000");
        CategoryResponse transport = category("Transport", "5000");
        expense(food, "400", 3);
        expense(food, "400", 3);
        expense(food, "100", 10);
        expense(transport, "200", 10);

        MonthlySummaryResponse summary = summaryService.monthlySummary(2026, 12);
        assertThat(summary.totalSpent()).isEqualByComparingTo("1100");
        assertThat(summary.expenseCount()).isEqualTo(4);
        assertThat(summary.topCategory()).isEqualTo("Food");
        // 1100 / 31 days = 35.48
        assertThat(summary.averagePerDay()).isEqualByComparingTo("35.48");

        assertThat(summary.byCategory()).hasSize(2);
        assertThat(summary.byCategory().get(0).categoryName()).isEqualTo("Food");
        assertThat(summary.byCategory().get(0).total()).isEqualByComparingTo("900");
        assertThat(summary.byCategory().get(0).percentUsed()).isEqualByComparingTo("90.00");
        assertThat(summary.byCategory().get(0).alertLevel()).isEqualTo("WARNING");
        assertThat(summary.byCategory().get(1).alertLevel()).isEqualTo("OK");

        assertThat(summary.dailyTotals()).hasSize(31);
        assertThat(summary.dailyTotals().get(2).total()).isEqualByComparingTo("800");
        assertThat(summary.dailyTotals().get(9).total()).isEqualByComparingTo("300");
        assertThat(summary.dailyTotals().get(0).total()).isEqualByComparingTo("0");
    }

    @Test
    void budgetAlertLevelsAtWarningAndExceededBoundaries() {
        CategoryResponse food = category("Food", "1000");
        CategoryResponse transport = category("Transport", "1000");
        CategoryResponse other = category("Other", null);
        expense(food, "800", 5);       // exactly 80% -> WARNING
        expense(transport, "1200", 5); // 120% -> EXCEEDED
        expense(other, "50", 5);       // no budget -> no alert

        List<BudgetAlertResponse> alerts = summaryService.budgetAlerts(2026, 12);
        assertThat(alerts).hasSize(2);
        // Worst first: Transport at 120%, then Food at 80%.
        assertThat(alerts.get(0).categoryName()).isEqualTo("Transport");
        assertThat(alerts.get(0).level()).isEqualTo("EXCEEDED");
        assertThat(alerts.get(0).percentUsed()).isEqualByComparingTo("120.00");
        assertThat(alerts.get(0).remaining()).isEqualByComparingTo("-200.00");
        assertThat(alerts.get(0).message()).contains("exceeded");

        assertThat(alerts.get(1).categoryName()).isEqualTo("Food");
        assertThat(alerts.get(1).level()).isEqualTo("WARNING");
        assertThat(alerts.get(1).percentUsed()).isEqualByComparingTo("80.00");
        assertThat(alerts.get(1).remaining()).isEqualByComparingTo("200.00");
    }

    @Test
    void summaryIgnoresOtherMonths() {
        CategoryResponse food = category("Food", "1000");
        expenseService.createExpense(new ExpenseRequest(new BigDecimal("500"), "November spend",
                LocalDate.of(2026, 11, 15), food.id(), PaymentMethod.CASH, null));
        expense(food, "100", 5);

        MonthlySummaryResponse summary = summaryService.monthlySummary(2026, 12);
        assertThat(summary.totalSpent()).isEqualByComparingTo("100");
        assertThat(summary.expenseCount()).isEqualTo(1);
    }
}
