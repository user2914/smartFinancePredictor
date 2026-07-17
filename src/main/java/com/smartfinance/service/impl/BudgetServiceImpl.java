package com.smartfinance.service.impl;

import com.smartfinance.dto.request.BudgetRequest;
import com.smartfinance.dto.response.BudgetResponse;
import com.smartfinance.entity.Budget;
import com.smartfinance.entity.User;
import com.smartfinance.exception.BadRequestException;
import com.smartfinance.exception.ResourceNotFoundException;
import com.smartfinance.mapper.EntityMapper;
import com.smartfinance.repository.BudgetRepository;
import com.smartfinance.repository.ExpenseRepository;
import com.smartfinance.repository.UserRepository;
import com.smartfinance.service.BudgetService;
import com.smartfinance.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BudgetServiceImpl implements BudgetService {

    private final BudgetRepository budgetRepository;
    private final UserRepository userRepository;
    private final ExpenseRepository expenseRepository;
    private final NotificationService notificationService;
    private final EntityMapper mapper;

    @Value("${app.budget.warning-threshold-percent:80}")
    private double warningThreshold;

    @Value("${app.budget.overspend-threshold-percent:100}")
    private double overspendThreshold;

    private User getUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));
    }

    private Budget getBudgetCheckOwner(Long id, Long userId) {
        Budget budget = budgetRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Budget", "id", id));
        if (!budget.getUser().getId().equals(userId)) {
            throw new RuntimeException("Unauthorized access to budget");
        }
        return budget;
    }

    @Override
    @Transactional
    public BudgetResponse createBudget(Long userId, BudgetRequest request) {
        if (budgetRepository.existsByUserIdAndCategoryAndMonthAndYear(
                userId, request.getCategory(), request.getMonth(), request.getYear())) {
            throw new BadRequestException("Budget already exists for this category in the specified month.");
        }

        // Calculate initial spent amount if there are already expenses
        BigDecimal spentAmount = expenseRepository.sumByUserIdAndCategoryAndMonthAndYear(
                userId, request.getCategory(), request.getMonth(), request.getYear());

        Budget budget = Budget.builder()
                .user(getUser(userId))
                .category(request.getCategory())
                .limitAmount(request.getLimitAmount())
                .spentAmount(spentAmount)
                .month(request.getMonth())
                .year(request.getYear())
                .build();

        updateStatusAndAlert(userId, budget);
        return mapper.toBudgetResponse(budgetRepository.save(budget));
    }

    @Override
    @Transactional
    public BudgetResponse updateBudget(Long id, Long userId, BudgetRequest request) {
        Budget budget = getBudgetCheckOwner(id, userId);

        // Check if changing category/month/year to an existing one
        if (!budget.getCategory().equals(request.getCategory()) ||
            !budget.getMonth().equals(request.getMonth()) ||
            !budget.getYear().equals(request.getYear())) {
            
            if (budgetRepository.existsByUserIdAndCategoryAndMonthAndYear(
                    userId, request.getCategory(), request.getMonth(), request.getYear())) {
                throw new BadRequestException("Another budget already exists for this category in the specified month.");
            }
        }

        budget.setCategory(request.getCategory());
        budget.setLimitAmount(request.getLimitAmount());
        budget.setMonth(request.getMonth());
        budget.setYear(request.getYear());

        // Recalculate spent amount based on potentially new category/date
        BigDecimal spentAmount = expenseRepository.sumByUserIdAndCategoryAndMonthAndYear(
                userId, request.getCategory(), request.getMonth(), request.getYear());
        budget.setSpentAmount(spentAmount);

        updateStatusAndAlert(userId, budget);
        return mapper.toBudgetResponse(budgetRepository.save(budget));
    }

    @Override
    @Transactional
    public void deleteBudget(Long id, Long userId) {
        Budget budget = getBudgetCheckOwner(id, userId);
        budgetRepository.delete(budget);
    }

    @Override
    @Transactional(readOnly = true)
    public List<BudgetResponse> getCurrentMonthBudgets(Long userId) {
        // We'll just return for the current system date month/year
        java.time.LocalDate now = java.time.LocalDate.now();
        return budgetRepository.findCurrentMonthBudgets(userId, now.getMonthValue(), now.getYear())
                .stream().map(mapper::toBudgetResponse).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<BudgetResponse> getAllBudgets(Long userId) {
        return budgetRepository.findByUserId(userId).stream()
                .map(mapper::toBudgetResponse).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void updateBudgetSpending(Long userId, String category, int month, int year, BigDecimal newExpenseAmount) {
        budgetRepository.findByUserIdAndCategoryAndMonthAndYear(userId, category, month, year)
                .ifPresent(budget -> {
                    BigDecimal spentAmount = expenseRepository.sumByUserIdAndCategoryAndMonthAndYear(
                            userId, category, month, year);
                    budget.setSpentAmount(spentAmount);
                    updateStatusAndAlert(userId, budget);
                    budgetRepository.save(budget);
                });
    }

    private void updateStatusAndAlert(Long userId, Budget budget) {
        double usage = budget.getUsagePercent();
        String oldStatus = budget.getStatus();
        
        if (usage >= overspendThreshold) {
            budget.setStatus("EXCEEDED");
            if (!"EXCEEDED".equals(oldStatus)) {
                notificationService.createNotification(userId, 
                    "Budget Exceeded", 
                    "You have exceeded your " + budget.getCategory() + " budget for " + budget.getMonth() + "/" + budget.getYear(), 
                    "OVERSPENDING_ALERT");
            }
        } else if (usage >= warningThreshold) {
            budget.setStatus("WARNING");
            if (!"WARNING".equals(oldStatus) && !"EXCEEDED".equals(oldStatus)) {
                notificationService.createNotification(userId, 
                    "Budget Warning", 
                    "You have used " + String.format("%.0f", usage) + "% of your " + budget.getCategory() + " budget.", 
                    "BUDGET_LIMIT_WARNING");
            }
        } else {
            budget.setStatus("ACTIVE");
        }
    }
}
