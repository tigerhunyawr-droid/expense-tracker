package com.taimoor.expense.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import com.taimoor.expense.dto.CategoryRequest;
import com.taimoor.expense.dto.CategoryResponse;
import com.taimoor.expense.service.CategoryService;
import java.math.BigDecimal;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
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
class ExpenseControllerTest {

    private static final String API_KEY = "dev-secret-key-change-me";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CategoryService categoryService;

    private UUID foodId;

    @BeforeEach
    void setUp() {
        CategoryResponse food = categoryService.createCategory(
                new CategoryRequest("Food", "#e76f51", "food", new BigDecimal("10000")));
        foodId = food.id();
    }

    private String expenseJson(String amount, String date) {
        return """
                {"amount":%s,"description":"Lunch","date":"%s",
                 "categoryId":"%s","paymentMethod":"CASH"}"""
                .formatted(amount, date, foodId);
    }

    @Test
    void missingApiKeyIsUnauthorized() throws Exception {
        mockMvc.perform(post("/api/v1/expenses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(expenseJson("100", "2026-12-10")))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void zeroAmountIsBadRequest() throws Exception {
        mockMvc.perform(post("/api/v1/expenses")
                        .header("X-API-Key", API_KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(expenseJson("0", "2026-12-10")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Validation failed"))
                .andExpect(jsonPath("$.errors.amount").exists());
    }

    @Test
    void futureDateIsBadRequest() throws Exception {
        mockMvc.perform(post("/api/v1/expenses")
                        .header("X-API-Key", API_KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(expenseJson("100", "2999-01-01")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.date").exists());
    }

    @Test
    void unknownCategoryIsNotFound() throws Exception {
        mockMvc.perform(post("/api/v1/expenses")
                        .header("X-API-Key", API_KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"amount":100,"description":"Lunch","date":"2026-12-10",
                                 "categoryId":"00000000-0000-0000-0000-000000000000",
                                 "paymentMethod":"CASH"}"""))
                .andExpect(status().isNotFound());
    }

    @Test
    void createGetUpdateAndDeleteExpense() throws Exception {
        MvcResult created = mockMvc.perform(post("/api/v1/expenses")
                        .header("X-API-Key", API_KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(expenseJson("250.50", "2026-12-10")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.amount").value(250.50))
                .andExpect(jsonPath("$.categoryName").value("Food"))
                .andReturn();
        String id = JsonPath.read(created.getResponse().getContentAsString(), "$.id");

        mockMvc.perform(get("/api/v1/expenses/" + id).header("X-API-Key", API_KEY))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.description").value("Lunch"));

        mockMvc.perform(put("/api/v1/expenses/" + id)
                        .header("X-API-Key", API_KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(expenseJson("300", "2026-12-11")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.amount").value(300.00));

        mockMvc.perform(delete("/api/v1/expenses/" + id).header("X-API-Key", API_KEY))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/expenses/" + id).header("X-API-Key", API_KEY))
                .andExpect(status().isNotFound());
    }

    @Test
    void listExpensesFiltersByCategoryAndMonth() throws Exception {
        mockMvc.perform(post("/api/v1/expenses")
                        .header("X-API-Key", API_KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(expenseJson("100", "2026-12-05")))
                .andExpect(status().isCreated());
        mockMvc.perform(post("/api/v1/expenses")
                        .header("X-API-Key", API_KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(expenseJson("200", "2026-11-05")))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/v1/expenses?categoryId=" + foodId)
                        .header("X-API-Key", API_KEY))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(2));

        mockMvc.perform(get("/api/v1/expenses?from=2026-12-01&to=2026-12-31")
                        .header("X-API-Key", API_KEY))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    void exportCsvReturnsCsvFile() throws Exception {
        mockMvc.perform(post("/api/v1/expenses")
                        .header("X-API-Key", API_KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(expenseJson("250.50", "2026-12-10")))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/v1/expenses/export?year=2026&month=12")
                        .header("X-API-Key", API_KEY))
                .andExpect(status().isOk())
                .andExpect(content().contentType("text/csv"))
                .andExpect(header().string("Content-Disposition",
                        "attachment; filename=\"expenses-2026-12-01-to-2026-12-31.csv\""))
                .andExpect(content().string(org.hamcrest.Matchers.containsString(
                        "2026-12-10,Lunch,Food,250.50,CASH,")));
    }
}
