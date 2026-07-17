package com.smartfinance.repository;

import com.smartfinance.entity.Expense;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Repository for Expense entity — includes search, filter, and aggregate queries.
 */
@Repository
public interface ExpenseRepository extends JpaRepository<Expense, Long> {

    Page<Expense> findByUserIdOrderByExpenseDateDesc(Long userId, Pageable pageable);

    Page<Expense> findByUserIdAndCategoryOrderByExpenseDateDesc(
            Long userId, String category, Pageable pageable);

    Page<Expense> findByUserIdAndExpenseDateBetweenOrderByExpenseDateDesc(
            Long userId, LocalDate startDate, LocalDate endDate, Pageable pageable);

    Page<Expense> findByUserIdAndTitleContainingIgnoreCaseOrderByExpenseDateDesc(
            Long userId, String title, Pageable pageable);

    /** All expenses for a given month and year */
    @Query("SELECT e FROM Expense e WHERE e.user.id = :userId " +
           "AND MONTH(e.expenseDate) = :month AND YEAR(e.expenseDate) = :year " +
           "ORDER BY e.expenseDate DESC")
    List<Expense> findByUserIdAndMonthAndYear(
            @Param("userId") Long userId,
            @Param("month")  int month,
            @Param("year")   int year);

    /** Total expenses for a given month and year */
    @Query("SELECT COALESCE(SUM(e.amount), 0) FROM Expense e " +
           "WHERE e.user.id = :userId " +
           "AND MONTH(e.expenseDate) = :month AND YEAR(e.expenseDate) = :year")
    BigDecimal sumByUserIdAndMonthAndYear(
            @Param("userId") Long userId,
            @Param("month")  int month,
            @Param("year")   int year);

    /** Total expenses for a category in a given month and year */
    @Query("SELECT COALESCE(SUM(e.amount), 0) FROM Expense e " +
           "WHERE e.user.id = :userId AND e.category = :category " +
           "AND MONTH(e.expenseDate) = :month AND YEAR(e.expenseDate) = :year")
    BigDecimal sumByUserIdAndCategoryAndMonthAndYear(
            @Param("userId")   Long userId,
            @Param("category") String category,
            @Param("month")    int month,
            @Param("year")     int year);

    /** Total expenses for all time */
    @Query("SELECT COALESCE(SUM(e.amount), 0) FROM Expense e WHERE e.user.id = :userId")
    BigDecimal sumAllByUserId(@Param("userId") Long userId);

    /** Monthly expense totals for trend charts */
    @Query("SELECT YEAR(e.expenseDate), MONTH(e.expenseDate), SUM(e.amount) " +
           "FROM Expense e WHERE e.user.id = :userId " +
           "GROUP BY YEAR(e.expenseDate), MONTH(e.expenseDate) " +
           "ORDER BY YEAR(e.expenseDate), MONTH(e.expenseDate)")
    List<Object[]> findMonthlyTotals(@Param("userId") Long userId);

    /** Expense totals by category — for pie chart */
    @Query("SELECT e.category, SUM(e.amount) FROM Expense e " +
           "WHERE e.user.id = :userId " +
           "GROUP BY e.category ORDER BY SUM(e.amount) DESC")
    List<Object[]> findCategoryTotals(@Param("userId") Long userId);

    /** Last 5 expense records for dashboard recent transactions */
    List<Expense> findTop5ByUserIdOrderByExpenseDateDesc(Long userId);

    /** Last N months of expenses — for Moving Average prediction */
    @Query(value = "SELECT YEAR(expense_date) as yr, MONTH(expense_date) as mo, " +
                   "SUM(amount) as total FROM expense " +
                   "WHERE user_id = :userId " +
                   "GROUP BY YEAR(expense_date), MONTH(expense_date) " +
                   "ORDER BY yr DESC, mo DESC LIMIT :months",
           nativeQuery = true)
    List<Object[]> findLastNMonthsTotals(
            @Param("userId") Long userId,
            @Param("months") int months);
}
