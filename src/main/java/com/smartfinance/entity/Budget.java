package com.smartfinance.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Budget entity — monthly spending limit per category per user.
 */
@Entity
@Table(name = "budget",
       uniqueConstraints = {
           @UniqueConstraint(name = "uq_budget_user_cat_month",
                            columnNames = {"user_id", "category", "month", "year"})
       },
       indexes = {
           @Index(name = "idx_budget_user_id", columnList = "user_id"),
           @Index(name = "idx_budget_period",  columnList = "user_id,month,year")
       })
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class Budget {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false,
                foreignKey = @ForeignKey(name = "fk_budget_user"))
    private User user;

    /** Expense category this budget limit applies to */
    @Column(nullable = false, length = 50)
    private String category;

    /** Maximum allowed spending for this category in this month */
    @Column(name = "limit_amount", nullable = false, precision = 15, scale = 2)
    private BigDecimal limitAmount;

    /** Amount spent so far — auto-updated on every expense save */
    @Column(name = "spent_amount", nullable = false, precision = 15, scale = 2)
    @Builder.Default
    private BigDecimal spentAmount = BigDecimal.ZERO;

    /** Month number 1–12 */
    @Column(nullable = false)
    private Integer month;

    /** Four-digit year e.g. 2024 */
    @Column(nullable = false)
    private Integer year;

    /**
     * Budget status:
     * ACTIVE | WARNING (≥80%) | EXCEEDED (>100%) | CLOSED
     */
    @Column(nullable = false, length = 20)
    @Builder.Default
    private String status = "ACTIVE";

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    /** Convenience: percentage of budget used (0–100+) */
    @Transient
    public double getUsagePercent() {
        if (limitAmount == null || limitAmount.compareTo(BigDecimal.ZERO) == 0) return 0;
        return spentAmount.divide(limitAmount, 4, java.math.RoundingMode.HALF_UP)
                          .multiply(BigDecimal.valueOf(100))
                          .doubleValue();
    }
}
