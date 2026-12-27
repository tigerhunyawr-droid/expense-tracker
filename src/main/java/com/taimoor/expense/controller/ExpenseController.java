package com.taimoor.expense.controller;

import com.taimoor.expense.dto.ExpenseRequest;
import com.taimoor.expense.dto.ExpenseResponse;
import com.taimoor.expense.dto.PageResponse;
import com.taimoor.expense.service.CsvExportService;
import com.taimoor.expense.service.ExpenseService;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Expenses: record one, look one up, list with filters, edit, delete,
 * and export as CSV.
 *
 * <p>Listing is newest first. The CSV export takes either a whole month
 * ({@code year} + {@code month}) or an explicit {@code from}/{@code to}
 * date range; with neither it exports everything.
 */
@RestController
@RequestMapping("/api/v1/expenses")
public class ExpenseController {

    private final ExpenseService expenseService;
    private final CsvExportService csvExportService;

    public ExpenseController(ExpenseService expenseService,
                             CsvExportService csvExportService) {
        this.expenseService = expenseService;
        this.csvExportService = csvExportService;
    }

    @PostMapping
    public ResponseEntity<ExpenseResponse> createExpense(@Valid @RequestBody ExpenseRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(expenseService.createExpense(request));
    }

    @GetMapping("/{id}")
    public ExpenseResponse getExpense(@PathVariable UUID id) {
        return expenseService.getExpense(id);
    }

    @GetMapping
    public PageResponse<ExpenseResponse> listExpenses(
            @RequestParam(required = false) UUID categoryId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @PageableDefault(size = 20, sort = "date", direction = Sort.Direction.DESC) Pageable pageable) {
        return expenseService.listExpenses(categoryId, from, to, pageable);
    }

    @PutMapping("/{id}")
    public ExpenseResponse updateExpense(@PathVariable UUID id,
                                         @Valid @RequestBody ExpenseRequest request) {
        return expenseService.updateExpense(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteExpense(@PathVariable UUID id) {
        expenseService.deleteExpense(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/export")
    public ResponseEntity<String> exportCsv(
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) Integer month,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        if (year != null && month != null) {
            YearMonth yearMonth = YearMonth.of(year, month);
            from = yearMonth.atDay(1);
            to = yearMonth.atEndOfMonth();
        }
        if (from == null) {
            from = LocalDate.of(1970, 1, 1);
        }
        if (to == null) {
            to = LocalDate.now();
        }
        String csv = csvExportService.exportCsv(from, to);
        String filename = "expenses-" + from + "-to-" + to + ".csv";
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + filename + "\"")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(csv);
    }
}
