package com.smartfinance.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * Report entity — tracks generated PDF and Excel financial reports.
 */
@Entity
@Table(name = "reports",
       indexes = {
           @Index(name = "idx_reports_user_id", columnList = "user_id"),
           @Index(name = "idx_reports_period",  columnList = "user_id,year,month")
       })
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class Report {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false,
                foreignKey = @ForeignKey(name = "fk_reports_user"))
    private User user;

    /** Human-readable name e.g. "Monthly Report - June 2024" */
    @Column(name = "report_name", nullable = false, length = 150)
    private String reportName;

    /** Absolute server-side file path */
    @Column(name = "file_path", nullable = false, length = 500)
    private String filePath;

    /**
     * Report type: PDF | EXCEL
     */
    @Column(name = "report_type", nullable = false, length = 10)
    private String reportType;

    /** Report month (1–12), null for annual reports */
    @Column
    private Integer month;

    /** Report year */
    @Column
    private Integer year;

    @CreationTimestamp
    @Column(name = "generated_at", nullable = false, updatable = false)
    private LocalDateTime generatedAt;
}
