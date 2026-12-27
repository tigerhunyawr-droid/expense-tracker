package com.taimoor.expense.dto;

import java.util.List;

/** A page of results, in the same shape as the Day 5 service. */
public record PageResponse<T>(
        List<T> content,
        int page,
        int size,
        long totalElements,
        int totalPages,
        boolean first,
        boolean last) {
}
