package com.smartfinance.service;

import com.smartfinance.dto.request.ExpenseRequest;
import com.smartfinance.dto.response.ExpenseResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;

public interface ExpenseService {
    ExpenseResponse addExpense(Long userId, ExpenseRequest request);
    ExpenseResponse updateExpense(Long id, Long userId, ExpenseRequest request);
    void deleteExpense(Long id, Long userId);
    ExpenseResponse getExpenseById(Long id, Long userId);
    
    Page<ExpenseResponse> getAllExpenses(Long userId, Pageable pageable);
    Page<ExpenseResponse> filterByCategory(Long userId, String category, Pageable pageable);
    Page<ExpenseResponse> filterByDateRange(Long userId, LocalDate startDate, LocalDate endDate, Pageable pageable);
    Page<ExpenseResponse> searchByTitle(Long userId, String title, Pageable pageable);
}
