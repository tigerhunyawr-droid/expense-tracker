package com.taimoor.expense.service;

import com.taimoor.expense.dto.CategoryRequest;
import com.taimoor.expense.dto.CategoryResponse;
import com.taimoor.expense.model.Category;
import com.taimoor.expense.repository.CategoryRepository;
import com.taimoor.expense.repository.ExpenseRepository;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Categories: the buckets expenses are filed under. Names are unique
 * (case-insensitive) so the same category cannot be created twice by
 * accident. A category that still has expenses cannot be deleted — delete
 * or move its expenses first, so no expense is ever left without a
 * category.
 */
@Service
@Transactional
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final ExpenseRepository expenseRepository;

    public CategoryService(CategoryRepository categoryRepository,
                           ExpenseRepository expenseRepository) {
        this.categoryRepository = categoryRepository;
        this.expenseRepository = expenseRepository;
    }

    @Transactional(readOnly = true)
    public List<CategoryResponse> listCategories() {
        return categoryRepository.findAll().stream()
                .sorted((a, b) -> a.getName().compareToIgnoreCase(b.getName()))
                .map(CategoryService::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public CategoryResponse getCategory(UUID id) {
        return toResponse(findById(id));
    }

    @Transactional(readOnly = true)
    public Category findById(UUID id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Category not found: " + id));
    }

    public CategoryResponse createCategory(CategoryRequest request) {
        if (categoryRepository.existsByNameIgnoreCase(request.name().trim())) {
            throw new IllegalArgumentException(
                    "A category named '" + request.name().trim() + "' already exists.");
        }
        Category category = new Category(request.name().trim(), request.color(),
                request.icon(), request.monthlyBudget());
        return toResponse(categoryRepository.save(category));
    }

    public CategoryResponse updateCategory(UUID id, CategoryRequest request) {
        Category category = findById(id);
        String newName = request.name().trim();
        if (!category.getName().equalsIgnoreCase(newName)
                && categoryRepository.existsByNameIgnoreCase(newName)) {
            throw new IllegalArgumentException(
                    "A category named '" + newName + "' already exists.");
        }
        category.setName(newName);
        category.setColor(request.color());
        category.setIcon(request.icon());
        category.setMonthlyBudget(request.monthlyBudget());
        return toResponse(categoryRepository.save(category));
    }

    public void deleteCategory(UUID id) {
        Category category = findById(id);
        if (expenseRepository.existsByCategoryId(id)) {
            throw new IllegalStateException(
                    "Category '" + category.getName()
                            + "' still has expenses and cannot be deleted.");
        }
        categoryRepository.delete(category);
    }

    static CategoryResponse toResponse(Category category) {
        return new CategoryResponse(
                category.getId(), category.getName(), category.getColor(),
                category.getIcon(), category.getMonthlyBudget(), category.getCreatedAt());
    }
}
