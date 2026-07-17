package com.smartfinance.controller;

import com.smartfinance.entity.Report;
import com.smartfinance.security.UserDetailsImpl;
import com.smartfinance.service.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;

    /**
     * Generate and download a monthly PDF report.
     */
    @GetMapping("/monthly")
    public ResponseEntity<byte[]> generateMonthlyReport(
            @RequestParam int month,
            @RequestParam int year,
            @AuthenticationPrincipal UserDetailsImpl userDetails) {

        byte[] pdf = reportService.generateMonthlyReportPdf(userDetails.getId(), month, year);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=SFP_Report_" + month + "_" + year + ".pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }

    /**
     * Get list of previously generated reports.
     */
    @GetMapping("/history")
    public ResponseEntity<List<Report>> getReportHistory(
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        return ResponseEntity.ok(reportService.getReportHistory(userDetails.getId()));
    }
}
