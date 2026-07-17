package com.smartfinance.service.impl;

import com.smartfinance.dto.request.ExpenseRequest;
import com.smartfinance.dto.response.ExpenseResponse;
import com.smartfinance.entity.Expense;
import com.smartfinance.entity.User;
import com.smartfinance.exception.ResourceNotFoundException;
import com.smartfinance.mapper.EntityMapper;
import com.smartfinance.repository.ExpenseRepository;
import com.smartfinance.repository.UserRepository;
import com.smartfinance.service.BudgetService;
import com.smartfinance.service.ExpenseService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class ExpenseServiceImpl implements ExpenseService {

    private final ExpenseRepository expenseRepository;
    private final UserRepository userRepository;
    private final BudgetService budgetService;
    private final EntityMapper mapper;

    private User getUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));
    }

    private Expense getExpenseCheckOwner(Long id, Long userId) {
        Expense expense = expenseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Expense", "id", id));
        if (!expense.getUser().getId().equals(userId)) {
            throw new RuntimeException("Unauthorized access to expense record");
        }
        return expense;
    }

    @Override
    @Transactional
    public ExpenseResponse addExpense(Long userId, ExpenseRequest request) {
        Expense expense = Expense.builder()
                .user(getUser(userId))
                .title(request.getTitle())
                .amount(request.getAmount())
                .category(request.getCategory())
                .expenseDate(request.getExpenseDate())
                .description(request.getDescription())
                .build();
        
        Expense saved = expenseRepository.save(expense);
        
        // Update budget and trigger alerts if needed
        budgetService.updateBudgetSpending(userId, request.getCategory(), 
                request.getExpenseDate().getMonthValue(), 
                request.getExpenseDate().getYear(), 
                request.getAmount());

        return mapper.toExpenseResponse(saved);
    }

    @Override
    @Transactional
    public ExpenseResponse updateExpense(Long id, Long userId, ExpenseRequest request) {
        Expense expense = getExpenseCheckOwner(id, userId);
        
        // If amount or category or date changed, we should technically revert old budget 
        // and apply new budget. For simplicity in this version, we will just sync 
        // the entire budget for that category/month by recalculating it.
        
        expense.setTitle(request.getTitle());
        expense.setAmount(request.getAmount());
        expense.setCategory(request.getCategory());
        expense.setExpenseDate(request.getExpenseDate());
        expense.setDescription(request.getDescription());
        
        Expense saved = expenseRepository.save(expense);
        
        // Re-sync budget for the new date/category
        budgetService.updateBudgetSpending(userId, request.getCategory(), 
                request.getExpenseDate().getMonthValue(), 
                request.getExpenseDate().getYear(), 
                BigDecimal.ZERO); // The impl will recalculate from DB

        return mapper.toExpenseResponse(saved);
    }

    @Override
    @Transactional
    public void deleteExpense(Long id, Long userId) {
        Expense expense = getExpenseCheckOwner(id, userId);
        expenseRepository.delete(expense);
        
        // Re-sync budget
        budgetService.updateBudgetSpending(userId, expense.getCategory(), 
                expense.getExpenseDate().getMonthValue(), 
                expense.getExpenseDate().getYear(), 
                BigDecimal.ZERO);
    }

    @Override
    @Transactional(readOnly = true)
    public ExpenseResponse getExpenseById(Long id, Long userId) {
        return mapper.toExpenseResponse(getExpenseCheckOwner(id, userId));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ExpenseResponse> getAllExpenses(Long userId, Pageable pageable) {
        return expenseRepository.findByUserIdOrderByExpenseDateDesc(userId, pageable)
                .map(mapper::toExpenseResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ExpenseResponse> filterByCategory(Long userId, String category, Pageable pageable) {
        return expenseRepository.findByUserIdAndCategoryOrderByExpenseDateDesc(userId, category, pageable)
                .map(mapper::toExpenseResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ExpenseResponse> filterByDateRange(Long userId, LocalDate startDate, LocalDate endDate, Pageable pageable) {
        return expenseRepository.findByUserIdAndExpenseDateBetweenOrderByExpenseDateDesc(userId, startDate, endDate, pageable)
                .map(mapper::toExpenseResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ExpenseResponse> searchByTitle(Long userId, String title, Pageable pageable) {
        return expenseRepository.findByUserIdAndTitleContainingIgnoreCaseOrderByExpenseDateDesc(userId, title, pageable)
                .map(mapper::toExpenseResponse);
    }
}
