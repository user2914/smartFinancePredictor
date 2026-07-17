package com.smartfinance.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Prediction entity — stores AI-generated financial forecasts.
 */
@Entity
@Table(name = "prediction",
       indexes = {
           @Index(name = "idx_prediction_user_id", columnList = "user_id"),
           @Index(name = "idx_prediction_period",  columnList = "user_id,target_year,target_month")
       })
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class Prediction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false,
                foreignKey = @ForeignKey(name = "fk_prediction_user"))
    private User user;

    /** Target prediction month (1–12) */
    @Column(name = "target_month", nullable = false)
    private Integer targetMonth;

    /** Target prediction year (e.g. 2024) */
    @Column(name = "target_year", nullable = false)
    private Integer targetYear;

    /** Predicted total expense for target month */
    @Column(name = "predicted_expense", nullable = false, precision = 15, scale = 2)
    private BigDecimal predictedExpense;

    /** Predicted total savings for target month */
    @Column(name = "predicted_savings", nullable = false, precision = 15, scale = 2)
    private BigDecimal predictedSavings;

    /** Predicted total income for target month */
    @Column(name = "predicted_income", nullable = false, precision = 15, scale = 2)
    private BigDecimal predictedIncome;

    /**
     * Algorithm used to generate prediction:
     * MOVING_AVERAGE | LINEAR_REGRESSION
     */
    @Column(name = "algorithm_used", nullable = false, length = 50)
    private String algorithmUsed;

    /** Confidence score 0.00–100.00 */
    @Column(name = "confidence_score", precision = 5, scale = 2)
    private BigDecimal confidenceScore;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
}
