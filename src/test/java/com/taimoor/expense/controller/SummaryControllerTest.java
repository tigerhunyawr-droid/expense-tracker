package com.taimoor.expense.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class SummaryControllerTest {

    private static final String API_KEY = "dev-secret-key-change-me";

    @Autowired
    private MockMvc mockMvc;

    private String createCategory(String name, String budget) throws Exception {
        MvcResult created = mockMvc.perform(post("/api/v1/categories")
                        .header("X-API-Key", API_KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"%s","color":"#e76f51","icon":"other",
                                 "monthlyBudget":%s}""".formatted(name, budget)))
                .andExpect(status().isCreated())
                .andReturn();
        return JsonPath.read(created.getResponse().getContentAsString(), "$.id");
    }

    private void createExpense(String categoryId, String amount, String date) throws Exception {
        mockMvc.perform(post("/api/v1/expenses")
                        .header("X-API-Key", API_KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"amount":%s,"description":"Spend","date":"%s",
                                 "categoryId":"%s","paymentMethod":"CASH"}"""
                                .formatted(amount, date, categoryId)))
                .andExpect(status().isCreated());
    }

    @Test
    void monthlySummaryReturnsTotalsAndDailySeries() throws Exception {
        String foodId = createCategory("Food", "1000");
        createExpense(foodId, "800", "2026-12-05");
        createExpense(foodId, "100", "2026-12-05");

        mockMvc.perform(get("/api/v1/summary/monthly?year=2026&month=12")
                        .header("X-API-Key", API_KEY))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalSpent").value(900.00))
                .andExpect(jsonPath("$.expenseCount").value(2))
                .andExpect(jsonPath("$.topCategory").value("Food"))
                .andExpect(jsonPath("$.dailyTotals.length()").value(31))
                .andExpect(jsonPath("$.dailyTotals[4].total").value(900.00))
                .andExpect(jsonPath("$.byCategory[0].categoryName").value("Food"))
                .andExpect(jsonPath("$.byCategory[0].percentUsed").value(90.00))
                .andExpect(jsonPath("$.byCategory[0].alertLevel").value("WARNING"));
    }

    @Test
    void budgetAlertsFlagExceededCategory() throws Exception {
        String foodId = createCategory("Food", "1000");
        createExpense(foodId, "1500", "2026-12-05");

        mockMvc.perform(get("/api/v1/summary/budgets?year=2026&month=12")
                        .header("X-API-Key", API_KEY))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].level").value("EXCEEDED"))
                .andExpect(jsonPath("$[0].remaining").value(-500.00))
                .andExpect(jsonPath("$[0].percentUsed").value(150.00));
    }

    @Test
    void invalidMonthIsBadRequest() throws Exception {
        mockMvc.perform(get("/api/v1/summary/monthly?year=2026&month=13")
                        .header("X-API-Key", API_KEY))
                .andExpect(status().isBadRequest());
    }

    @Test
    void summaryRequiresApiKey() throws Exception {
        mockMvc.perform(get("/api/v1/summary/monthly?year=2026&month=12"))
                .andExpect(status().isUnauthorized());
    }
}
