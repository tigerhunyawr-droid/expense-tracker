package com.taimoor.expense.filter;

import static org.assertj.core.api.Assertions.assertThat;

import com.taimoor.expense.config.ExpenseProperties;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

class RateLimitFilterTest {

    private final ExpenseProperties properties = new ExpenseProperties(
            new ExpenseProperties.Budget(80),
            new ExpenseProperties.RateLimit(2, true),
            false);

    private MockHttpServletRequest post(String uri) {
        MockHttpServletRequest request = new MockHttpServletRequest("POST", uri);
        request.setRemoteAddr("127.0.0.1");
        return request;
    }

    @Test
    void twoWritesPassAndThirdIsRejectedWith429() throws Exception {
        RateLimitFilter filter = new RateLimitFilter(properties);

        filter.doFilter(post("/api/v1/expenses"), new MockHttpServletResponse(),
                new MockFilterChain());
        filter.doFilter(post("/api/v1/expenses"), new MockHttpServletResponse(),
                new MockFilterChain());

        MockHttpServletResponse response = new MockHttpServletResponse();
        filter.doFilter(post("/api/v1/expenses"), response, new MockFilterChain());
        assertThat(response.getStatus()).isEqualTo(429);
        assertThat(response.getContentAsString()).contains("Too many requests");
    }

    @Test
    void readsAreNotRateLimited() throws Exception {
        RateLimitFilter filter = new RateLimitFilter(properties);
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/v1/expenses");
        request.setRemoteAddr("127.0.0.1");
        MockFilterChain chain = new MockFilterChain();
        filter.doFilter(request, new MockHttpServletResponse(), chain);
        assertThat(chain.getRequest()).isNotNull();
    }
}
