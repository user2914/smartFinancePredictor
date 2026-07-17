package com.smartfinance.service.impl;

import com.smartfinance.dto.response.DashboardResponse;
import com.smartfinance.mapper.EntityMapper;
import com.smartfinance.repository.BudgetRepository;
import com.smartfinance.repository.ExpenseRepository;
import com.smartfinance.repository.IncomeRepository;
import com.smartfinance.repository.NotificationRepository;
import com.smartfinance.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements DashboardService {

    private final IncomeRepository incomeRepository;
    private final ExpenseRepository expenseRepository;
    private final BudgetRepository budgetRepository;
    private final NotificationRepository notificationRepository;
    private final EntityMapper mapper;

    @Override
    @Transactional(readOnly = true)
    public DashboardResponse getDashboardData(Long userId) {
        LocalDate now = LocalDate.now();
        int month = now.getMonthValue();
        int year = now.getYear();

        BigDecimal totalIncome = incomeRepository.sumAllByUserId(userId);
        BigDecimal totalExpense = expenseRepository.sumAllByUserId(userId);
        BigDecimal totalSavings = totalIncome.subtract(totalExpense);

        BigDecimal monthlyIncome = incomeRepository.sumByUserIdAndMonthAndYear(userId, month, year);
        BigDecimal monthlyExpense = expenseRepository.sumByUserIdAndMonthAndYear(userId, month, year);
        BigDecimal monthlySavings = monthlyIncome.subtract(monthlyExpense);
        
        // Sum of all budget limits for current month
        BigDecimal monthlyBudget = budgetRepository.findCurrentMonthBudgets(userId, month, year).stream()
                .map(b -> b.getLimitAmount())
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        double healthScore = calculateHealthScore(totalIncome, totalExpense, monthlyIncome, monthlyExpense);
        String healthStatus = getHealthStatus(healthScore);

        return DashboardResponse.builder()
                .totalIncome(totalIncome)
                .totalExpense(totalExpense)
                .totalSavings(totalSavings)
                .monthlyBudget(monthlyBudget)
                .monthlyIncome(monthlyIncome)
                .monthlyExpense(monthlyExpense)
                .monthlySavings(monthlySavings)
                .healthScore(healthScore)
                .healthStatus(healthStatus)
                .unreadNotifications(notificationRepository.countByUserIdAndIsReadFalse(userId))
                .recentIncomes(incomeRepository.findTop5ByUserIdOrderByIncomeDateDesc(userId)
                        .stream().map(mapper::toIncomeResponse).collect(Collectors.toList()))
                .recentExpenses(expenseRepository.findTop5ByUserIdOrderByExpenseDateDesc(userId)
                        .stream().map(mapper::toExpenseResponse).collect(Collectors.toList()))
                .monthlyIncomeChart(mapChartData(incomeRepository.findMonthlyTotals(userId)))
                .monthlyExpenseChart(mapChartData(expenseRepository.findMonthlyTotals(userId)))
                .savingsTrendChart(calculateSavingsTrend(userId))
                .expenseCategoryChart(mapCategoryData(expenseRepository.findCategoryTotals(userId)))
                .currentMonthBudgets(budgetRepository.findCurrentMonthBudgets(userId, month, year)
                        .stream().map(mapper::toBudgetResponse).collect(Collectors.toList()))
                .currentMonth(month)
                .currentYear(year)
                .generatedAt(now)
                .build();
    }

    private double calculateHealthScore(BigDecimal totalIncome, BigDecimal totalExpense, 
                                        BigDecimal monthlyIncome, BigDecimal monthlyExpense) {
        if (totalIncome.compareTo(BigDecimal.ZERO) == 0) return 0;
        
        double overallSavingsRate = totalIncome.subtract(totalExpense)
                .divide(totalIncome, 4, java.math.RoundingMode.HALF_UP).doubleValue();
                
        double monthlySavingsRate = 0;
        if (monthlyIncome.compareTo(BigDecimal.ZERO) > 0) {
            monthlySavingsRate = monthlyIncome.subtract(monthlyExpense)
                    .divide(monthlyIncome, 4, java.math.RoundingMode.HALF_UP).doubleValue();
        }
        
        // Weight: 60% overall, 40% monthly
        double score = (overallSavingsRate * 60) + (monthlySavingsRate * 40);
        
        // Normalize to 0-100
        score = Math.max(0, Math.min(100, score + 50)); // shifted so 0% savings = 50 score
        return Math.round(score * 10.0) / 10.0;
    }

    private String getHealthStatus(double score) {
        if (score >= 80) return "EXCELLENT";
        if (score >= 60) return "GOOD";
        if (score >= 40) return "FAIR";
        return "POOR";
    }

    private List<Map<String, Object>> mapChartData(List<Object[]> queryResults) {
        List<Map<String, Object>> result = new ArrayList<>();
        for (Object[] row : queryResults) {
            Map<String, Object> map = new HashMap<>();
            map.put("year", row[0]);
            map.put("month", row[1]);
            map.put("amount", row[2]);
            result.add(map);
        }
        return result;
    }

    private List<Map<String, Object>> mapCategoryData(List<Object[]> queryResults) {
        List<Map<String, Object>> result = new ArrayList<>();
        for (Object[] row : queryResults) {
            Map<String, Object> map = new HashMap<>();
            map.put("category", row[0]);
            map.put("amount", row[1]);
            result.add(map);
        }
        return result;
    }

    private List<Map<String, Object>> calculateSavingsTrend(Long userId) {
        // Simplified: just merge income and expense arrays manually or let frontend do it
        return new ArrayList<>(); // Leaving empty for now, frontend can calc from income & expense
    }
}
