package com.taimoor.expense.service;

import com.taimoor.expense.model.Expense;
import com.taimoor.expense.repository.ExpenseRepository;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * CSV export of expenses, in RFC 4180 shape: comma-separated, double
 * quotes doubled, and any field containing a comma, quote or newline
 * wrapped in quotes. The export is streamed as plain text by the
 * controller, so a spreadsheet opens it directly.
 */
@Service
@Transactional(readOnly = true)
public class CsvExportService {

    private static final String HEADER = "date,description,category,amount,payment_method,notes";

    private final ExpenseRepository expenseRepository;

    public CsvExportService(ExpenseRepository expenseRepository) {
        this.expenseRepository = expenseRepository;
    }

    /** All expenses between two dates, inclusive, oldest first. */
    public String exportCsv(LocalDate from, LocalDate to) {
        List<Expense> expenses = expenseRepository.findByDateBetweenOrderByDateAsc(from, to);
        return buildCsv(expenses);
    }

    static String buildCsv(List<Expense> expenses) {
        StringBuilder csv = new StringBuilder(HEADER).append("\r\n");
        for (Expense expense : expenses) {
            csv.append(expense.getDate().format(DateTimeFormatter.ISO_LOCAL_DATE)).append(',')
                    .append(escape(expense.getDescription())).append(',')
                    .append(escape(expense.getCategory().getName())).append(',')
                    .append(expense.getAmount()).append(',')
                    .append(expense.getPaymentMethod()).append(',')
                    .append(escape(expense.getNotes()))
                    .append("\r\n");
        }
        return csv.toString();
    }

    private static String escape(String value) {
        if (value == null) {
            return "";
        }
        if (value.contains(",") || value.contains("\"")
                || value.contains("\n") || value.contains("\r")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }
}
