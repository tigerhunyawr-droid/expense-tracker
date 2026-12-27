package com.taimoor.expense.config;

import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Swagger UI setup. The API uses the same {@code X-API-Key} header auth as
 * the Day 2 Secure REST API, so the docs declare it as a security scheme.
 */
@Configuration
@SecurityScheme(
        name = "apiKey",
        type = SecuritySchemeType.APIKEY,
        in = io.swagger.v3.oas.annotations.enums.SecuritySchemeIn.HEADER,
        paramName = "X-API-Key",
        description = "API key from the APP_API_KEY environment variable "
                + "('dev-secret-key-change-me' in local development).")
public class OpenApiConfig {

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Expense Tracker")
                        .version("1.0.0")
                        .description("Day 6 of the 30-day portfolio: categorized "
                                + "expenses, monthly summaries with chart data, "
                                + "per-category budget alerts, and CSV export, "
                                + "with a React dashboard."));
    }
}
