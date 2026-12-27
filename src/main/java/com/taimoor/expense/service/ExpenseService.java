package com.taimoor.expense.service;

import com.taimoor.expense.dto.ExpenseRequest;
import com.taimoor.expense.dto.ExpenseResponse;
import com.taimoor.expense.dto.PageResponse;
import com.taimoor.expense.model.Category;
import com.taimoor.expense.model.Expense;
import com.taimoor.expense.repository.ExpenseRepository;
import java.time.LocalDate;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Expenses: create, read, update, delete, and filtered listing.
 *
 * <p>Every write resolves the category first, so an expense can never
 * point at a category that does not exist. Amounts are normalized to two
 * decimal places on write.
 */
@Service
@Transactional
public class ExpenseService {

    private final ExpenseRepository expenseRepository;
    private final CategoryService categoryService;

    public ExpenseService(ExpenseRepository expenseRepository,
                          CategoryService categoryService) {
        this.expenseRepository = expenseRepository;
        this.categoryService = categoryService;
    }

    public ExpenseResponse createExpense(ExpenseRequest request) {
        Category category = categoryService.findById(request.categoryId());
        Expense expense = new Expense(
                request.amount().setScale(2, java.math.RoundingMode.HALF_UP),
                request.description().trim(), request.date(), category,
                request.paymentMethod(),
                request.notes() == null ? null : request.notes().trim());
        return toResponse(expenseRepository.save(expense));
    }

    @Transactional(readOnly = true)
    public ExpenseResponse getExpense(UUID id) {
        return toResponse(findById(id));
    }

    @Transactional(readOnly = true)
    public Expense findById(UUID id) {
        return expenseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Expense not found: " + id));
    }

    /**
     * Lists expenses, newest first. Any filter may be omitted: no category
     * means all categories, no dates means all time.
     */
    @Transactional(readOnly = true)
    public PageResponse<ExpenseResponse> listExpenses(UUID categoryId,
                                                      LocalDate from, LocalDate to,
                                                      Pageable pageable) {
        Page<Expense> page;
        if (categoryId != null && from != null && to != null) {
            page = expenseRepository.findByCategoryIdAndDateBetween(categoryId, from, to, pageable);
        } else if (categoryId != null) {
            page = expenseRepository.findByCategoryId(categoryId, pageable);
        } else if (from != null && to != null) {
            page = expenseRepository.findByDateBetween(from, to, pageable);
        } else {
            page = expenseRepository.findAll(pageable);
        }
        return new PageResponse<>(
                page.map(ExpenseService::toResponse).getContent(),
                page.getNumber(), page.getSize(), page.getTotalElements(),
                page.getTotalPages(), page.isFirst(), page.isLast());
    }

    public ExpenseResponse updateExpense(UUID id, ExpenseRequest request) {
        Expense expense = findById(id);
        Category category = categoryService.findById(request.categoryId());
        expense.setAmount(request.amount().setScale(2, java.math.RoundingMode.HALF_UP));
        expense.setDescription(request.description().trim());
        expense.setDate(request.date());
        expense.setCategory(category);
        expense.setPaymentMethod(request.paymentMethod());
        expense.setNotes(request.notes() == null ? null : request.notes().trim());
        expense.touchUpdatedAt();
        return toResponse(expenseRepository.save(expense));
    }

    public void deleteExpense(UUID id) {
        expenseRepository.delete(findById(id));
    }

    static ExpenseResponse toResponse(Expense expense) {
        return new ExpenseResponse(
                expense.getId(), expense.getAmount(), expense.getDescription(),
                expense.getDate(), expense.getCategory().getId(),
                expense.getCategory().getName(), expense.getPaymentMethod(),
                expense.getNotes(), expense.getCreatedAt(), expense.getUpdatedAt());
    }
}
