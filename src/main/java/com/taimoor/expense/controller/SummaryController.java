package com.taimoor.expense.controller;

import com.taimoor.expense.dto.BudgetAlertResponse;
import com.taimoor.expense.dto.MonthlySummaryResponse;
import com.taimoor.expense.service.SummaryService;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.time.LocalDate;
import java.util.List;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Summaries: one month's totals (with per-category breakdown and daily
 * totals for the charts) and the month's budget alerts.
 *
 * <p>With no parameters both endpoints answer for the current month.
 */
@RestController
@RequestMapping("/api/v1/summary")
@Validated
public class SummaryController {

    private final SummaryService summaryService;

    public SummaryController(SummaryService summaryService) {
        this.summaryService = summaryService;
    }

    @GetMapping("/monthly")
    public MonthlySummaryResponse monthlySummary(
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) @Min(1) @Max(12) Integer month) {
        LocalDate now = LocalDate.now();
        return summaryService.monthlySummary(
                year == null ? now.getYear() : year,
                month == null ? now.getMonthValue() : month);
    }

    @GetMapping("/budgets")
    public List<BudgetAlertResponse> budgetAlerts(
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) @Min(1) @Max(12) Integer month) {
        LocalDate now = LocalDate.now();
        return summaryService.budgetAlerts(
                year == null ? now.getYear() : year,
                month == null ? now.getMonthValue() : month);
    }
}
