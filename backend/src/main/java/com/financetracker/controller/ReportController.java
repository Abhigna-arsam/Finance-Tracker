package com.financetracker.controller;

import com.financetracker.config.CurrentUserResolver;
import com.financetracker.service.ReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    @Autowired private ReportService reportService;
    @Autowired private CurrentUserResolver currentUserResolver;

    @GetMapping("/income/export")
    public ResponseEntity<byte[]> exportIncome() throws IOException {
        Long userId = currentUserResolver.getCurrentUserId();
        byte[] data = reportService.generateIncomeReport(userId);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=income-report.xlsx")
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(data);
    }

    @GetMapping("/expense/export")
    public ResponseEntity<byte[]> exportExpense() throws IOException {
        Long userId = currentUserResolver.getCurrentUserId();
        byte[] data = reportService.generateExpenseReport(userId);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=expense-report.xlsx")
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(data);
    }
}
