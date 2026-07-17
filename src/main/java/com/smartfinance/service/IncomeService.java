package com.smartfinance.service;

import com.smartfinance.dto.request.IncomeRequest;
import com.smartfinance.dto.response.IncomeResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;

public interface IncomeService {
    IncomeResponse addIncome(Long userId, IncomeRequest request);
    IncomeResponse updateIncome(Long id, Long userId, IncomeRequest request);
    void deleteIncome(Long id, Long userId);
    IncomeResponse getIncomeById(Long id, Long userId);
    
    Page<IncomeResponse> getAllIncomes(Long userId, Pageable pageable);
    Page<IncomeResponse> filterByCategory(Long userId, String category, Pageable pageable);
    Page<IncomeResponse> filterByDateRange(Long userId, LocalDate startDate, LocalDate endDate, Pageable pageable);
    Page<IncomeResponse> searchByTitle(Long userId, String title, Pageable pageable);
}
