package com.smartfinance.service.impl;

import com.smartfinance.dto.request.IncomeRequest;
import com.smartfinance.dto.response.IncomeResponse;
import com.smartfinance.entity.Income;
import com.smartfinance.entity.User;
import com.smartfinance.exception.ResourceNotFoundException;
import com.smartfinance.mapper.EntityMapper;
import com.smartfinance.repository.IncomeRepository;
import com.smartfinance.repository.UserRepository;
import com.smartfinance.service.IncomeService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class IncomeServiceImpl implements IncomeService {

    private final IncomeRepository incomeRepository;
    private final UserRepository userRepository;
    private final EntityMapper mapper;

    private User getUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));
    }

    private Income getIncomeCheckOwner(Long id, Long userId) {
        Income income = incomeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Income", "id", id));
        if (!income.getUser().getId().equals(userId)) {
            throw new RuntimeException("Unauthorized access to income record");
        }
        return income;
    }

    @Override
    @Transactional
    public IncomeResponse addIncome(Long userId, IncomeRequest request) {
        Income income = Income.builder()
                .user(getUser(userId))
                .title(request.getTitle())
                .amount(request.getAmount())
                .category(request.getCategory())
                .incomeDate(request.getIncomeDate())
                .description(request.getDescription())
                .build();
        return mapper.toIncomeResponse(incomeRepository.save(income));
    }

    @Override
    @Transactional
    public IncomeResponse updateIncome(Long id, Long userId, IncomeRequest request) {
        Income income = getIncomeCheckOwner(id, userId);
        
        income.setTitle(request.getTitle());
        income.setAmount(request.getAmount());
        income.setCategory(request.getCategory());
        income.setIncomeDate(request.getIncomeDate());
        income.setDescription(request.getDescription());
        
        return mapper.toIncomeResponse(incomeRepository.save(income));
    }

    @Override
    @Transactional
    public void deleteIncome(Long id, Long userId) {
        Income income = getIncomeCheckOwner(id, userId);
        incomeRepository.delete(income);
    }

    @Override
    @Transactional(readOnly = true)
    public IncomeResponse getIncomeById(Long id, Long userId) {
        return mapper.toIncomeResponse(getIncomeCheckOwner(id, userId));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<IncomeResponse> getAllIncomes(Long userId, Pageable pageable) {
        return incomeRepository.findByUserIdOrderByIncomeDateDesc(userId, pageable)
                .map(mapper::toIncomeResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<IncomeResponse> filterByCategory(Long userId, String category, Pageable pageable) {
        return incomeRepository.findByUserIdAndCategoryOrderByIncomeDateDesc(userId, category, pageable)
                .map(mapper::toIncomeResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<IncomeResponse> filterByDateRange(Long userId, LocalDate startDate, LocalDate endDate, Pageable pageable) {
        return incomeRepository.findByUserIdAndIncomeDateBetweenOrderByIncomeDateDesc(userId, startDate, endDate, pageable)
                .map(mapper::toIncomeResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<IncomeResponse> searchByTitle(Long userId, String title, Pageable pageable) {
        return incomeRepository.findByUserIdAndTitleContainingIgnoreCaseOrderByIncomeDateDesc(userId, title, pageable)
                .map(mapper::toIncomeResponse);
    }
}
