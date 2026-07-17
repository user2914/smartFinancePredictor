package com.smartfinance.repository;

import com.smartfinance.entity.Budget;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for Budget entity.
 */
@Repository
public interface BudgetRepository extends JpaRepository<Budget, Long> {

    /** All budgets for a user in a given month and year */
    List<Budget> findByUserIdAndMonthAndYear(Long userId, int month, int year);

    /** Specific budget for a user, category, month, and year */
    Optional<Budget> findByUserIdAndCategoryAndMonthAndYear(
            Long userId, String category, int month, int year);

    /** All budgets for a user */
    List<Budget> findByUserId(Long userId);

    /** Budgets with exceeded or warning status for a user */
    @Query("SELECT b FROM Budget b WHERE b.user.id = :userId " +
           "AND b.status IN ('WARNING', 'EXCEEDED') " +
           "ORDER BY b.year DESC, b.month DESC")
    List<Budget> findAlertBudgets(@Param("userId") Long userId);

    /** Check if a budget already exists */
    boolean existsByUserIdAndCategoryAndMonthAndYear(
            Long userId, String category, int month, int year);

    /** All budgets for current month */
    @Query("SELECT b FROM Budget b WHERE b.user.id = :userId " +
           "AND b.month = :month AND b.year = :year " +
           "ORDER BY b.category ASC")
    List<Budget> findCurrentMonthBudgets(
            @Param("userId") Long userId,
            @Param("month")  int month,
            @Param("year")   int year);
}
