package com.taimoor.expense.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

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
class CategoryServiceTest {

    @Autowired
    private CategoryService categoryService;

    @Autowired
    private ExpenseService expenseService;

    private CategoryRequest foodRequest() {
        return new CategoryRequest("Food", "#e76f51", "food", new BigDecimal("10000"));
    }

    @Test
    void createAndListCategoriesSortedByName() {
        categoryService.createCategory(new CategoryRequest("Transport", "#2a9d8f", "bus", null));
        categoryService.createCategory(foodRequest());

        var categories = categoryService.listCategories();
        assertThat(categories).extracting(CategoryResponse::name)
                .containsExactly("Food", "Transport");
    }

    @Test
    void duplicateNameIsRejectedCaseInsensitively() {
        categoryService.createCategory(foodRequest());
        assertThatThrownBy(() -> categoryService.createCategory(
                new CategoryRequest("food", "#000000", "food", null)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("already exists");
    }

    @Test
    void renameToExistingNameIsRejected() {
        CategoryResponse food = categoryService.createCategory(foodRequest());
        categoryService.createCategory(new CategoryRequest("Transport", "#2a9d8f", "bus", null));
        assertThatThrownBy(() -> categoryService.updateCategory(food.id(),
                new CategoryRequest("Transport", "#e76f51", "food", null)))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void updateCategoryChangesBudgetAndColour() {
        CategoryResponse food = categoryService.createCategory(foodRequest());
        CategoryResponse updated = categoryService.updateCategory(food.id(),
                new CategoryRequest("Food", "#123456", "food", new BigDecimal("12000")));
        assertThat(updated.color()).isEqualTo("#123456");
        assertThat(updated.monthlyBudget()).isEqualByComparingTo("12000");
    }

    @Test
    void deleteCategoryWithExpensesIsRejected() {
        CategoryResponse food = categoryService.createCategory(foodRequest());
        expenseService.createExpense(new ExpenseRequest(new BigDecimal("100"), "Lunch",
                LocalDate.of(2026, 12, 10), food.id(), PaymentMethod.CASH, null));

        assertThatThrownBy(() -> categoryService.deleteCategory(food.id()))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("still has expenses");
        assertThat(categoryService.getCategory(food.id()).name()).isEqualTo("Food");
    }

    @Test
    void deleteEmptyCategoryWorks() {
        CategoryResponse food = categoryService.createCategory(foodRequest());
        categoryService.deleteCategory(food.id());
        assertThatThrownBy(() -> categoryService.getCategory(food.id()))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void getUnknownCategoryThrowsNotFound() {
        assertThatThrownBy(() -> categoryService.getCategory(java.util.UUID.randomUUID()))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
