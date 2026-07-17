package com.smartfinance.service;

import com.smartfinance.dto.request.BudgetRequest;
import com.smartfinance.dto.response.BudgetResponse;

import java.math.BigDecimal;
import java.util.List;

public interface BudgetService {
    BudgetResponse createBudget(Long userId, BudgetRequest request);
    BudgetResponse updateBudget(Long id, Long userId, BudgetRequest request);
    void deleteBudget(Long id, Long userId);
    List<BudgetResponse> getCurrentMonthBudgets(Long userId);
    List<BudgetResponse> getAllBudgets(Long userId);
    
    /** Core logic: update spending for a category/month and trigger alerts */
    void updateBudgetSpending(Long userId, String category, int month, int year, BigDecimal newExpenseAmount);
}
