package com.smartfinance.controller;

import com.smartfinance.dto.request.BudgetRequest;
import com.smartfinance.dto.response.BudgetResponse;
import com.smartfinance.dto.response.MessageResponse;
import com.smartfinance.security.UserDetailsImpl;
import com.smartfinance.service.BudgetService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/budget")
@RequiredArgsConstructor
public class BudgetController {

    private final BudgetService budgetService;

    @PostMapping
    public ResponseEntity<BudgetResponse> createBudget(
            @Valid @RequestBody BudgetRequest request,
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        return ResponseEntity.ok(budgetService.createBudget(userDetails.getId(), request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<BudgetResponse> updateBudget(
            @PathVariable Long id,
            @Valid @RequestBody BudgetRequest request,
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        return ResponseEntity.ok(budgetService.updateBudget(id, userDetails.getId(), request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<MessageResponse> deleteBudget(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        budgetService.deleteBudget(id, userDetails.getId());
        return ResponseEntity.ok(MessageResponse.success("Budget deleted successfully"));
    }

    @GetMapping("/current")
    public ResponseEntity<List<BudgetResponse>> getCurrentMonthBudgets(
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        return ResponseEntity.ok(budgetService.getCurrentMonthBudgets(userDetails.getId()));
    }

    @GetMapping
    public ResponseEntity<List<BudgetResponse>> getAllBudgets(
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        return ResponseEntity.ok(budgetService.getAllBudgets(userDetails.getId()));
    }
}
