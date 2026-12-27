package com.taimoor.expense.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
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
class CategoryControllerTest {

    private static final String API_KEY = "dev-secret-key-change-me";

    @Autowired
    private MockMvc mockMvc;

    private static final String FOOD = """
            {"name":"Food","color":"#e76f51","icon":"food","monthlyBudget":10000}""";

    @Test
    void createGetListAndDeleteCategory() throws Exception {
        MvcResult created = mockMvc.perform(post("/api/v1/categories")
                        .header("X-API-Key", API_KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(FOOD))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Food"))
                .andExpect(jsonPath("$.monthlyBudget").value(10000))
                .andReturn();
        String id = JsonPath.read(created.getResponse().getContentAsString(), "$.id");

        mockMvc.perform(get("/api/v1/categories").header("X-API-Key", API_KEY))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Food"));

        mockMvc.perform(put("/api/v1/categories/" + id)
                        .header("X-API-Key", API_KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Food","color":"#123456","icon":"food",
                                 "monthlyBudget":12000}"""))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.color").value("#123456"));

        mockMvc.perform(delete("/api/v1/categories/" + id).header("X-API-Key", API_KEY))
                .andExpect(status().isNoContent());
    }

    @Test
    void duplicateCategoryNameIsBadRequest() throws Exception {
        mockMvc.perform(post("/api/v1/categories")
                        .header("X-API-Key", API_KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(FOOD))
                .andExpect(status().isCreated());
        mockMvc.perform(post("/api/v1/categories")
                        .header("X-API-Key", API_KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(FOOD))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Invalid request"));
    }

    @Test
    void invalidColourIsBadRequest() throws Exception {
        mockMvc.perform(post("/api/v1/categories")
                        .header("X-API-Key", API_KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Food","color":"red","icon":"food"}"""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Validation failed"));
    }

    @Test
    void deleteCategoryWithExpensesIsConflict() throws Exception {
        MvcResult created = mockMvc.perform(post("/api/v1/categories")
                        .header("X-API-Key", API_KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(FOOD))
                .andExpect(status().isCreated())
                .andReturn();
        String id = JsonPath.read(created.getResponse().getContentAsString(), "$.id");

        mockMvc.perform(post("/api/v1/expenses")
                        .header("X-API-Key", API_KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"amount":100,"description":"Lunch","date":"2026-12-10",
                                 "categoryId":"%s","paymentMethod":"CASH"}""".formatted(id)))
                .andExpect(status().isCreated());

        mockMvc.perform(delete("/api/v1/categories/" + id).header("X-API-Key", API_KEY))
                .andExpect(status().isConflict());
    }

    @Test
    void categoriesRequireApiKey() throws Exception {
        mockMvc.perform(get("/api/v1/categories"))
                .andExpect(status().isUnauthorized());
    }
}
