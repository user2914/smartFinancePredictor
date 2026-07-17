package com.smartfinance.dto.request;

import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Request DTO for creating/updating an expense record */
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class ExpenseRequest {

    @NotBlank(message = "Title is required")
    @Size(max = 100)
    private String title;

    @NotNull(message = "Amount is required")
    @DecimalMin(value = "0.01", message = "Amount must be greater than 0")
    @Digits(integer = 13, fraction = 2)
    private BigDecimal amount;

    @NotBlank(message = "Category is required")
    @Pattern(regexp = "FOOD|TRANSPORT|UTILITIES|HEALTHCARE|EDUCATION|ENTERTAINMENT|SHOPPING|RENT|EMI|INSURANCE|OTHER",
             message = "Invalid expense category")
    private String category;

    @NotNull(message = "Date is required")
    @PastOrPresent(message = "Expense date cannot be in the future")
    private LocalDate expenseDate;

    @Size(max = 500)
    private String description;
}
