package com.smartfinance.service.impl;

import com.itextpdf.text.*;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import com.smartfinance.entity.Expense;
import com.smartfinance.entity.Income;
import com.smartfinance.entity.Report;
import com.smartfinance.entity.User;
import com.smartfinance.repository.ExpenseRepository;
import com.smartfinance.repository.IncomeRepository;
import com.smartfinance.repository.ReportRepository;
import com.smartfinance.repository.UserRepository;
import com.smartfinance.service.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReportServiceImpl implements ReportService {

    private final IncomeRepository incomeRepository;
    private final ExpenseRepository expenseRepository;
    private final ReportRepository reportRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional
    public byte[] generateMonthlyReportPdf(Long userId, int month, int year) {
        User user = userRepository.findById(userId).orElseThrow();

        List<Income> incomes = incomeRepository.findByUserIdAndMonthAndYear(userId, month, year);
        List<Expense> expenses = expenseRepository.findByUserIdAndMonthAndYear(userId, month, year);

        BigDecimal totalIncome = incomeRepository.sumByUserIdAndMonthAndYear(userId, month, year);
        BigDecimal totalExpense = expenseRepository.sumByUserIdAndMonthAndYear(userId, month, year);
        BigDecimal totalSavings = totalIncome.subtract(totalExpense);

        ByteArrayOutputStream out = new ByteArrayOutputStream();

        try {
            Document document = new Document();
            PdfWriter.getInstance(document, out);
            document.open();

            // Title
            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 20, BaseColor.BLUE);
            Paragraph title = new Paragraph("Smart Finance Monthly Report", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            document.add(title);
            document.add(new Paragraph(" "));

            // Period & User
            document.add(new Paragraph("User: " + user.getFirstName() + " " + user.getLastName()));
            document.add(new Paragraph("Period: " + month + "/" + year));
            document.add(new Paragraph(" "));

            // Summary
            document.add(new Paragraph("Total Income: " + totalIncome));
            document.add(new Paragraph("Total Expense: " + totalExpense));
            document.add(new Paragraph("Total Savings: " + totalSavings));
            document.add(new Paragraph(" "));

            // Expenses Table
            document.add(new Paragraph("Expenses Breakdown", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14)));
            document.add(new Paragraph(" "));
            
            PdfPTable table = new PdfPTable(3);
            table.setWidthPercentage(100);
            table.addCell(getHeadCell("Date"));
            table.addCell(getHeadCell("Category"));
            table.addCell(getHeadCell("Amount"));

            for (Expense e : expenses) {
                table.addCell(e.getExpenseDate().toString());
                table.addCell(e.getCategory());
                table.addCell(e.getAmount().toString());
            }
            document.add(table);

            document.close();

            // Save history
            String filePath = "SFP_Report_" + month + "_" + year + ".pdf"; // Simulated path
            Report report = Report.builder()
                    .user(user)
                    .reportType("MONTHLY_PDF")
                    .month(month)
                    .year(year)
                    .filePath(filePath)
                    .generatedAt(LocalDateTime.now())
                    .build();
            reportRepository.save(report);

        } catch (Exception e) {
            throw new RuntimeException("Error generating PDF: " + e.getMessage());
        }

        return out.toByteArray();
    }

    private PdfPCell getHeadCell(String text) {
        PdfPCell cell = new PdfPCell(new Phrase(text));
        cell.setBackgroundColor(BaseColor.LIGHT_GRAY);
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        return cell;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Report> getReportHistory(Long userId) {
        return reportRepository.findByUserIdOrderByGeneratedAtDesc(userId);
    }
}
