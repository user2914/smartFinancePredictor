package com.smartfinance.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * Notification entity — in-app notifications for users.
 */
@Entity
@Table(name = "notifications",
       indexes = {
           @Index(name = "idx_notif_user_id", columnList = "user_id"),
           @Index(name = "idx_notif_is_read", columnList = "user_id,is_read"),
           @Index(name = "idx_notif_type",    columnList = "type")
       })
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false,
                foreignKey = @ForeignKey(name = "fk_notifications_user"))
    private User user;

    @Column(nullable = false, length = 150)
    private String title;

    @Column(nullable = false, length = 500)
    private String message;

    /**
     * Notification type:
     * BUDGET_LIMIT_WARNING | OVERSPENDING_ALERT | MONTHLY_REMINDER |
     * PREDICTION_READY | REPORT_GENERATED
     */
    @Column(nullable = false, length = 50)
    private String type;

    @Column(name = "is_read", nullable = false)
    @Builder.Default
    private Boolean isRead = false;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
}
