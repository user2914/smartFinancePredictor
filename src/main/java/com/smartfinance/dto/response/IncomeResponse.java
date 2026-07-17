package com.smartfinance.dto.response;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** Response DTO for Income records */
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class IncomeResponse {
    private Long id;
    private String title;
    private BigDecimal amount;
    private String category;
    private LocalDate incomeDate;
    private String description;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
