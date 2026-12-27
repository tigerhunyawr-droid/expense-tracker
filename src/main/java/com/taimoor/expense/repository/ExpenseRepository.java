package com.taimoor.expense.repository;

import com.taimoor.expense.model.Expense;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ExpenseRepository extends JpaRepository<Expense, UUID> {

    Page<Expense> findByCategoryId(UUID categoryId, Pageable pageable);

    Page<Expense> findByDateBetween(LocalDate from, LocalDate to, Pageable pageable);

    Page<Expense> findByCategoryIdAndDateBetween(UUID categoryId, LocalDate from,
                                                 LocalDate to, Pageable pageable);

    List<Expense> findByDateBetweenOrderByDateAsc(LocalDate from, LocalDate to);

    boolean existsByCategoryId(UUID categoryId);

    /**
     * Total spent per category inside a date range, as [categoryId, total]
     * rows. Categories with no spending in the range do not appear — the
     * caller fills them in with zero.
     */
    @Query("SELECT e.category.id, SUM(e.amount) FROM Expense e "
            + "WHERE e.date BETWEEN :from AND :to GROUP BY e.category.id")
    List<Object[]> sumByCategoryBetween(@Param("from") LocalDate from,
                                        @Param("to") LocalDate to);

    /**
     * Total spent per day inside a date range, as [date, total] rows.
     * Days with no spending do not appear — the caller fills them in
     * with zero so the chart has a point for every day.
     */
    @Query("SELECT e.date, SUM(e.amount) FROM Expense e "
            + "WHERE e.date BETWEEN :from AND :to GROUP BY e.date ORDER BY e.date")
    List<Object[]> sumByDayBetween(@Param("from") LocalDate from,
                                   @Param("to") LocalDate to);

    @Query("SELECT COALESCE(SUM(e.amount), 0) FROM Expense e "
            + "WHERE e.date BETWEEN :from AND :to")
    BigDecimal sumBetween(@Param("from") LocalDate from, @Param("to") LocalDate to);

    @Query("SELECT COALESCE(SUM(e.amount), 0) FROM Expense e "
            + "WHERE e.category.id = :categoryId AND e.date BETWEEN :from AND :to")
    BigDecimal sumByCategoryBetween(@Param("categoryId") UUID categoryId,
                                    @Param("from") LocalDate from,
                                    @Param("to") LocalDate to);

    long countByDateBetween(LocalDate from, LocalDate to);
}
