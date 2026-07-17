package com.smartfinance.mapper;

import com.smartfinance.dto.response.BudgetResponse;
import com.smartfinance.dto.response.ExpenseResponse;
import com.smartfinance.dto.response.IncomeResponse;
import com.smartfinance.dto.response.PredictionResponse;
import com.smartfinance.entity.Budget;
import com.smartfinance.entity.Expense;
import com.smartfinance.entity.Income;
import com.smartfinance.entity.Prediction;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * Manual mapper — replaces MapStruct (avoids annotation-processor issues with Java 24).
 */
@Component
public class EntityMapper {

    public IncomeResponse toIncomeResponse(Income income) {
        if (income == null) return null;
        return IncomeResponse.builder()
                .id(income.getId())
                .title(income.getTitle())
                .amount(income.getAmount())
                .category(income.getCategory())
                .incomeDate(income.getIncomeDate())
                .description(income.getDescription())
                .createdAt(income.getCreatedAt())
                .updatedAt(income.getUpdatedAt())
                .build();
    }

    public ExpenseResponse toExpenseResponse(Expense expense) {
        if (expense == null) return null;
        return ExpenseResponse.builder()
                .id(expense.getId())
                .title(expense.getTitle())
                .amount(expense.getAmount())
                .category(expense.getCategory())
                .expenseDate(expense.getExpenseDate())
                .description(expense.getDescription())
                .createdAt(expense.getCreatedAt())
                .updatedAt(expense.getUpdatedAt())
                .build();
    }

    public BudgetResponse toBudgetResponse(Budget budget) {
        if (budget == null) return null;

        BigDecimal limit   = budget.getLimitAmount() != null ? budget.getLimitAmount() : BigDecimal.ZERO;
        BigDecimal spent   = budget.getSpentAmount()  != null ? budget.getSpentAmount()  : BigDecimal.ZERO;
        BigDecimal remaining = limit.subtract(spent);

        return BudgetResponse.builder()
                .id(budget.getId())
                .category(budget.getCategory())
                .limitAmount(limit)
                .spentAmount(spent)
                .remainingAmount(remaining)
                .usagePercent(budget.getUsagePercent())
                .month(budget.getMonth())
                .year(budget.getYear())
                .status(budget.getStatus())
                .createdAt(budget.getCreatedAt())
                .updatedAt(budget.getUpdatedAt())
                .build();
    }

    public PredictionResponse toPredictionResponse(Prediction prediction) {
        if (prediction == null) return null;
        return PredictionResponse.builder()
                .id(prediction.getId())
                .targetMonth(prediction.getTargetMonth())
                .targetYear(prediction.getTargetYear())
                .predictedExpense(prediction.getPredictedExpense())
                .predictedSavings(prediction.getPredictedSavings())
                .predictedIncome(prediction.getPredictedIncome())
                .algorithmUsed(prediction.getAlgorithmUsed())
                .confidenceScore(prediction.getConfidenceScore())
                .createdAt(prediction.getCreatedAt())
                .build();
    }
}
