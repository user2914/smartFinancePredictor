package com.smartfinance.dto.request;

import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;

/** Request DTO for creating/updating a budget */
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class BudgetRequest {

    @NotBlank(message = "Category is required")
    @Pattern(regexp = "FOOD|TRANSPORT|UTILITIES|HEALTHCARE|EDUCATION|ENTERTAINMENT|SHOPPING|RENT|EMI|INSURANCE|OTHER",
             message = "Invalid expense category")
    private String category;

    @NotNull(message = "Limit amount is required")
    @DecimalMin(value = "1.00", message = "Budget limit must be at least 1")
    @Digits(integer = 13, fraction = 2)
    private BigDecimal limitAmount;

    @NotNull(message = "Month is required")
    @Min(value = 1, message = "Month must be between 1 and 12")
    @Max(value = 12, message = "Month must be between 1 and 12")
    private Integer month;

    @NotNull(message = "Year is required")
    @Min(value = 2020, message = "Year must be 2020 or later")
    @Max(value = 2100)
    private Integer year;
}
