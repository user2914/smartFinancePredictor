package com.smartfinance.repository;

import com.smartfinance.entity.Income;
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
 * Repository for Income entity — includes search, filter, and aggregate queries.
 */
@Repository
public interface IncomeRepository extends JpaRepository<Income, Long> {

    /** All income records for a user, newest first */
    Page<Income> findByUserIdOrderByIncomeDateDesc(Long userId, Pageable pageable);

    /** Filter by category */
    Page<Income> findByUserIdAndCategoryOrderByIncomeDateDesc(
            Long userId, String category, Pageable pageable);

    /** Filter by date range */
    Page<Income> findByUserIdAndIncomeDateBetweenOrderByIncomeDateDesc(
            Long userId, LocalDate startDate, LocalDate endDate, Pageable pageable);

    /** Search by title (case-insensitive) */
    Page<Income> findByUserIdAndTitleContainingIgnoreCaseOrderByIncomeDateDesc(
            Long userId, String title, Pageable pageable);

    /** All income for a specific month and year */
    @Query("SELECT i FROM Income i WHERE i.user.id = :userId " +
           "AND MONTH(i.incomeDate) = :month AND YEAR(i.incomeDate) = :year " +
           "ORDER BY i.incomeDate DESC")
    List<Income> findByUserIdAndMonthAndYear(
            @Param("userId") Long userId,
            @Param("month")  int month,
            @Param("year")   int year);

    /** Total income for a user in a given month/year */
    @Query("SELECT COALESCE(SUM(i.amount), 0) FROM Income i " +
           "WHERE i.user.id = :userId " +
           "AND MONTH(i.incomeDate) = :month AND YEAR(i.incomeDate) = :year")
    BigDecimal sumByUserIdAndMonthAndYear(
            @Param("userId") Long userId,
            @Param("month")  int month,
            @Param("year")   int year);

    /** Total income for a user across all time */
    @Query("SELECT COALESCE(SUM(i.amount), 0) FROM Income i WHERE i.user.id = :userId")
    BigDecimal sumAllByUserId(@Param("userId") Long userId);

    /** Monthly totals for a user — used for charts */
    @Query("SELECT YEAR(i.incomeDate), MONTH(i.incomeDate), SUM(i.amount) " +
           "FROM Income i WHERE i.user.id = :userId " +
           "GROUP BY YEAR(i.incomeDate), MONTH(i.incomeDate) " +
           "ORDER BY YEAR(i.incomeDate), MONTH(i.incomeDate)")
    List<Object[]> findMonthlyTotals(@Param("userId") Long userId);

    /** Income totals grouped by category */
    @Query("SELECT i.category, SUM(i.amount) FROM Income i " +
           "WHERE i.user.id = :userId " +
           "GROUP BY i.category ORDER BY SUM(i.amount) DESC")
    List<Object[]> findCategoryTotals(@Param("userId") Long userId);

    /** Recent income records (limit applied via Pageable) */
    List<Income> findTop5ByUserIdOrderByIncomeDateDesc(Long userId);
}
