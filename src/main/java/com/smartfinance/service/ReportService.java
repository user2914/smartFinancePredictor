package com.smartfinance.service;

import com.smartfinance.entity.Report;

import java.util.List;

public interface ReportService {
    byte[] generateMonthlyReportPdf(Long userId, int month, int year);
    List<Report> getReportHistory(Long userId);
}
