package com.taimoor.expense.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.taimoor.expense.dto.CategoryRequest;
import com.taimoor.expense.dto.CategoryResponse;
import com.taimoor.expense.dto.ExpenseRequest;
import com.taimoor.expense.dto.ExpenseResponse;
import com.taimoor.expense.model.PaymentMethod;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@Transactional
class ExpenseServiceTest {

    @Autowired
    private ExpenseService expenseService;

    @Autowired
    private CategoryService categoryService;

    private CategoryResponse food() {
        return categoryService.createCategory(
                new CategoryRequest("Food", "#e76f51", "food", new BigDecimal("10000")));
    }

    private ExpenseRequest request(UUID categoryId, String amount, LocalDate date) {
        return new ExpenseRequest(new BigDecimal(amount), "Lunch at the mess", date,
                categoryId, PaymentMethod.CASH, null);
    }

    @Test
    void createExpenseStoresAmountAndCategoryName() {
        CategoryResponse category = food();
        ExpenseResponse created = expenseService.createExpense(
                request(category.id(), "250.50", LocalDate.of(2026, 12, 10)));

        assertThat(created.id()).isNotNull();
        assertThat(created.amount()).isEqualByComparingTo("250.50");
        assertThat(created.description()).isEqualTo("Lunch at the mess");
        assertThat(created.categoryId()).isEqualTo(category.id());
        assertThat(created.categoryName()).isEqualTo("Food");
        assertThat(created.paymentMethod()).isEqualTo(PaymentMethod.CASH);
    }

    @Test
    void createExpenseRoundsAmountToTwoDecimals() {
        CategoryResponse category = food();
        ExpenseResponse created = expenseService.createExpense(
                request(category.id(), "100.555", LocalDate.of(2026, 12, 10)));
        assertThat(created.amount()).isEqualByComparingTo("100.56");
    }

    @Test
    void createExpenseWithUnknownCategoryThrowsNotFound() {
        assertThatThrownBy(() -> expenseService.createExpense(
                request(UUID.randomUUID(), "100", LocalDate.of(2026, 12, 10))))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void getExpenseByIdAndMissingExpense() {
        CategoryResponse category = food();
        ExpenseResponse created = expenseService.createExpense(
                request(category.id(), "100", LocalDate.of(2026, 12, 10)));

        assertThat(expenseService.getExpense(created.id()).description())
                .isEqualTo("Lunch at the mess");
        assertThatThrownBy(() -> expenseService.getExpense(UUID.randomUUID()))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void listExpensesFiltersByCategoryAndDateRange() {
        CategoryResponse foodCategory = food();
        CategoryResponse transport = categoryService.createCategory(
                new CategoryRequest("Transport", "#2a9d8f", "bus", new BigDecimal("5000")));
        expenseService.createExpense(request(foodCategory.id(), "100", LocalDate.of(2026, 12, 5)));
        expenseService.createExpense(request(foodCategory.id(), "200", LocalDate.of(2026, 12, 20)));
        expenseService.createExpense(request(transport.id(), "50", LocalDate.of(2026, 12, 5)));
        expenseService.createExpense(request(foodCategory.id(), "300", LocalDate.of(2026, 11, 30)));

        var byCategory = expenseService.listExpenses(foodCategory.id(), null, null,
                org.springframework.data.domain.PageRequest.of(0, 10));
        assertThat(byCategory.totalElements()).isEqualTo(3);

        var byRange = expenseService.listExpenses(null,
                LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31),
                org.springframework.data.domain.PageRequest.of(0, 10));
        assertThat(byRange.totalElements()).isEqualTo(3);

        var byBoth = expenseService.listExpenses(foodCategory.id(),
                LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31),
                org.springframework.data.domain.PageRequest.of(0, 10));
        assertThat(byBoth.totalElements()).isEqualTo(2);
    }

    @Test
    void updateExpenseChangesFields() {
        CategoryResponse foodCategory = food();
        CategoryResponse transport = categoryService.createCategory(
                new CategoryRequest("Transport", "#2a9d8f", "bus", new BigDecimal("5000")));
        ExpenseResponse created = expenseService.createExpense(
                request(foodCategory.id(), "100", LocalDate.of(2026, 12, 10)));

        ExpenseResponse updated = expenseService.updateExpense(created.id(),
                new ExpenseRequest(new BigDecimal("175"), "Bus fare", LocalDate.of(2026, 12, 11),
                        transport.id(), PaymentMethod.ONLINE, "weekly pass"));

        assertThat(updated.amount()).isEqualByComparingTo("175");
        assertThat(updated.description()).isEqualTo("Bus fare");
        assertThat(updated.categoryName()).isEqualTo("Transport");
        assertThat(updated.paymentMethod()).isEqualTo(PaymentMethod.ONLINE);
        assertThat(updated.notes()).isEqualTo("weekly pass");
    }

    @Test
    void deleteExpenseRemovesIt() {
        CategoryResponse category = food();
        ExpenseResponse created = expenseService.createExpense(
                request(category.id(), "100", LocalDate.of(2026, 12, 10)));
        expenseService.deleteExpense(created.id());
        assertThatThrownBy(() -> expenseService.getExpense(created.id()))
                .isInstanceOf(ResourceNotFoundException.class);
        assertThatThrownBy(() -> expenseService.deleteExpense(created.id()))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
