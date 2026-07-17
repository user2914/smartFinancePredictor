package com.smartfinance.dto.response;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Response DTO for Budget records */
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class BudgetResponse {
    private Long id;
    private String category;
    private BigDecimal limitAmount;
    private BigDecimal spentAmount;
    private BigDecimal remainingAmount;
    private double usagePercent;
    private Integer month;
    private Integer year;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
