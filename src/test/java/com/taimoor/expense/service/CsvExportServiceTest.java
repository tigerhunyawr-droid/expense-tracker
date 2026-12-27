package com.taimoor.expense.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.taimoor.expense.dto.CategoryRequest;
import com.taimoor.expense.dto.CategoryResponse;
import com.taimoor.expense.dto.ExpenseRequest;
import com.taimoor.expense.model.PaymentMethod;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@Transactional
class CsvExportServiceTest {

    @Autowired
    private CsvExportService csvExportService;

    @Autowired
    private CategoryService categoryService;

    @Autowired
    private ExpenseService expenseService;

    @Test
    void exportIncludesHeaderAndOneRowPerExpense() {
        CategoryResponse food = categoryService.createCategory(
                new CategoryRequest("Food", "#e76f51", "food", null));
        expenseService.createExpense(new ExpenseRequest(new BigDecimal("250.50"), "Lunch",
                LocalDate.of(2026, 12, 10), food.id(), PaymentMethod.CASH, "mess"));
        expenseService.createExpense(new ExpenseRequest(new BigDecimal("80"), "Tea",
                LocalDate.of(2026, 12, 11), food.id(), PaymentMethod.ONLINE, null));

        String csv = csvExportService.exportCsv(
                LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31));

        String[] lines = csv.split("\r\n");
        assertThat(lines[0]).isEqualTo("date,description,category,amount,payment_method,notes");
        assertThat(lines[1]).isEqualTo("2026-12-10,Lunch,Food,250.50,CASH,mess");
        assertThat(lines[2]).isEqualTo("2026-12-11,Tea,Food,80.00,ONLINE,");
    }

    @Test
    void exportEscapesCommasQuotesAndNewlines() {
        CategoryResponse food = categoryService.createCategory(
                new CategoryRequest("Food", "#e76f51", "food", null));
        expenseService.createExpense(new ExpenseRequest(new BigDecimal("100"),
                "Lunch, with \"friends\"", LocalDate.of(2026, 12, 10),
                food.id(), PaymentMethod.CASH, "line one\nline two"));

        String csv = csvExportService.exportCsv(
                LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31));

        assertThat(csv).contains("\"Lunch, with \"\"friends\"\"\"");
        assertThat(csv).contains("\"line one\nline two\"");
    }

    @Test
    void exportWithNoExpensesHasHeaderOnly() {
        String csv = csvExportService.exportCsv(
                LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31));
        assertThat(csv).isEqualTo("date,description,category,amount,payment_method,notes\r\n");
    }
}
