package com.smartfinance.dto.request;

import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Request DTO for creating/updating an income record */
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class IncomeRequest {

    @NotBlank(message = "Title is required")
    @Size(max = 100, message = "Title must be at most 100 characters")
    private String title;

    @NotNull(message = "Amount is required")
    @DecimalMin(value = "0.01", message = "Amount must be greater than 0")
    @Digits(integer = 13, fraction = 2, message = "Invalid amount format")
    private BigDecimal amount;

    @NotBlank(message = "Category is required")
    @Pattern(regexp = "SALARY|FREELANCE|BUSINESS|INVESTMENT|RENTAL|GIFT|BONUS|OTHER",
             message = "Invalid income category")
    private String category;

    @NotNull(message = "Date is required")
    @PastOrPresent(message = "Income date cannot be in the future")
    private LocalDate incomeDate;

    @Size(max = 500, message = "Description must be at most 500 characters")
    private String description;
}
