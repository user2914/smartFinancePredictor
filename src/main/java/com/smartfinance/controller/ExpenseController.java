package com.smartfinance.controller;

import com.smartfinance.dto.request.ExpenseRequest;
import com.smartfinance.dto.response.ExpenseResponse;
import com.smartfinance.dto.response.MessageResponse;
import com.smartfinance.security.UserDetailsImpl;
import com.smartfinance.service.ExpenseService;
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
@RequestMapping("/api/expense")
@RequiredArgsConstructor
public class ExpenseController {

    private final ExpenseService expenseService;

    @PostMapping
    public ResponseEntity<ExpenseResponse> addExpense(
            @Valid @RequestBody ExpenseRequest request,
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        return ResponseEntity.ok(expenseService.addExpense(userDetails.getId(), request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ExpenseResponse> updateExpense(
            @PathVariable Long id,
            @Valid @RequestBody ExpenseRequest request,
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        return ResponseEntity.ok(expenseService.updateExpense(id, userDetails.getId(), request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<MessageResponse> deleteExpense(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        expenseService.deleteExpense(id, userDetails.getId());
        return ResponseEntity.ok(MessageResponse.success("Expense deleted successfully"));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ExpenseResponse> getExpenseById(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        return ResponseEntity.ok(expenseService.getExpenseById(id, userDetails.getId()));
    }

    @GetMapping
    public ResponseEntity<Page<ExpenseResponse>> getAllExpenses(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(expenseService.getAllExpenses(userDetails.getId(), pageable));
    }

    @GetMapping("/filter/category")
    public ResponseEntity<Page<ExpenseResponse>> filterByCategory(
            @RequestParam String category,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(expenseService.filterByCategory(userDetails.getId(), category, pageable));
    }

    @GetMapping("/filter/date")
    public ResponseEntity<Page<ExpenseResponse>> filterByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(expenseService.filterByDateRange(userDetails.getId(), startDate, endDate, pageable));
    }

    @GetMapping("/search")
    public ResponseEntity<Page<ExpenseResponse>> searchByTitle(
            @RequestParam String title,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(expenseService.searchByTitle(userDetails.getId(), title, pageable));
    }
}
