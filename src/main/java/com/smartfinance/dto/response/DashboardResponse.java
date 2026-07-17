package com.smartfinance.dto.response;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/** Response DTO for the main dashboard */
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class DashboardResponse {

    // ── Summary cards ──────────────────────────────────────────────
    private BigDecimal totalIncome;
    private BigDecimal totalExpense;
    private BigDecimal totalSavings;
    private BigDecimal monthlyBudget;
    private BigDecimal monthlyIncome;
    private BigDecimal monthlyExpense;
    private BigDecimal monthlySavings;

    /** Financial Health Score 0–100 */
    private double healthScore;
    private String healthStatus;      // EXCELLENT | GOOD | FAIR | POOR

    // ── Notification count ─────────────────────────────────────────
    private long unreadNotifications;

    // ── Recent transactions ────────────────────────────────────────
    private List<IncomeResponse>   recentIncomes;
    private List<ExpenseResponse>  recentExpenses;

    // ── Chart data ─────────────────────────────────────────────────
    /** Monthly income totals: [{month: "Jan 2024", amount: 75000}, ...] */
    private List<Map<String, Object>> monthlyIncomeChart;

    /** Monthly expense totals */
    private List<Map<String, Object>> monthlyExpenseChart;

    /** Savings trend */
    private List<Map<String, Object>> savingsTrendChart;

    /** Expense by category: [{category: "FOOD", amount: 8500}, ...] */
    private List<Map<String, Object>> expenseCategoryChart;

    // ── Budget overview ────────────────────────────────────────────
    private List<BudgetResponse> currentMonthBudgets;

    // ── Meta ───────────────────────────────────────────────────────
    private int currentMonth;
    private int currentYear;
    private LocalDate generatedAt;
}
