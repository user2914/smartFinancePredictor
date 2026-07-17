package com.smartfinance.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Expense entity — stores all expense records for a user.
 */
@Entity
@Table(name = "expense",
       indexes = {
           @Index(name = "idx_expense_user_id",  columnList = "user_id"),
           @Index(name = "idx_expense_date",      columnList = "expense_date"),
           @Index(name = "idx_expense_category",  columnList = "category"),
           @Index(name = "idx_expense_user_date", columnList = "user_id,expense_date")
       })
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class Expense {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false,
                foreignKey = @ForeignKey(name = "fk_expense_user"))
    private User user;

    @Column(nullable = false, length = 100)
    private String title;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal amount;

    /**
     * Expense categories:
     * FOOD | TRANSPORT | UTILITIES | HEALTHCARE | EDUCATION |
     * ENTERTAINMENT | SHOPPING | RENT | EMI | INSURANCE | OTHER
     */
    @Column(nullable = false, length = 50)
    private String category;

    @Column(name = "expense_date", nullable = false)
    private LocalDate expenseDate;

    @Column(columnDefinition = "TEXT")
    private String description;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
