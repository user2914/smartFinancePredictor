package com.smartfinance.controller;

import com.smartfinance.dto.request.IncomeRequest;
import com.smartfinance.dto.response.IncomeResponse;
import com.smartfinance.dto.response.MessageResponse;
import com.smartfinance.security.UserDetailsImpl;
import com.smartfinance.service.IncomeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/income")
@RequiredArgsConstructor
public class IncomeController {

    private final IncomeService incomeService;

    @PostMapping
    public ResponseEntity<IncomeResponse> addIncome(
            @Valid @RequestBody IncomeRequest request,
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        return ResponseEntity.ok(incomeService.addIncome(userDetails.getId(), request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<IncomeResponse> updateIncome(
            @PathVariable Long id,
            @Valid @RequestBody IncomeRequest request,
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        return ResponseEntity.ok(incomeService.updateIncome(id, userDetails.getId(), request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<MessageResponse> deleteIncome(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        incomeService.deleteIncome(id, userDetails.getId());
        return ResponseEntity.ok(MessageResponse.success("Income deleted successfully"));
    }

    @GetMapping("/{id}")
    public ResponseEntity<IncomeResponse> getIncomeById(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        return ResponseEntity.ok(incomeService.getIncomeById(id, userDetails.getId()));
    }

    @GetMapping
    public ResponseEntity<Page<IncomeResponse>> getAllIncomes(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(incomeService.getAllIncomes(userDetails.getId(), pageable));
    }

    @GetMapping("/filter/category")
    public ResponseEntity<Page<IncomeResponse>> filterByCategory(
            @RequestParam String category,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(incomeService.filterByCategory(userDetails.getId(), category, pageable));
    }

    @GetMapping("/filter/date")
    public ResponseEntity<Page<IncomeResponse>> filterByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(incomeService.filterByDateRange(userDetails.getId(), startDate, endDate, pageable));
    }

    @GetMapping("/search")
    public ResponseEntity<Page<IncomeResponse>> searchByTitle(
            @RequestParam String title,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(incomeService.searchByTitle(userDetails.getId(), title, pageable));
    }
}
