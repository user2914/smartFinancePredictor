package com.smartfinance.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Income entity — stores all income records for a user.
 */
@Entity
@Table(name = "income",
       indexes = {
           @Index(name = "idx_income_user_id",   columnList = "user_id"),
           @Index(name = "idx_income_date",       columnList = "income_date"),
           @Index(name = "idx_income_category",   columnList = "category"),
           @Index(name = "idx_income_user_date",  columnList = "user_id,income_date")
       })
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class Income {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Owning user — cascade deletes income when user is deleted */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false,
                foreignKey = @ForeignKey(name = "fk_income_user"))
    private User user;

    @Column(nullable = false, length = 100)
    private String title;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal amount;

    /**
     * Income categories:
     * SALARY | FREELANCE | BUSINESS | INVESTMENT | RENTAL | GIFT | BONUS | OTHER
     */
    @Column(nullable = false, length = 50)
    private String category;

    @Column(name = "income_date", nullable = false)
    private LocalDate incomeDate;

    @Column(columnDefinition = "TEXT")
    private String description;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
