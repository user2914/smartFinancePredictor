package com.smartfinance.dto.response;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Response DTO for Prediction data */
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class PredictionResponse {
    private Long id;
    private Integer targetMonth;
    private Integer targetYear;
    private BigDecimal predictedExpense;
    private BigDecimal predictedSavings;
    private BigDecimal predictedIncome;
    private String algorithmUsed;
    private BigDecimal confidenceScore;
    private LocalDateTime createdAt;
}
