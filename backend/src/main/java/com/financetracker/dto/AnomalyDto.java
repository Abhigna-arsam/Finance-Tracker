package com.financetracker.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

public class AnomalyDto {

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class Response {
        private Long expenseId;
        private BigDecimal amount;
        private String category;
        private LocalDate date;
        private String description;
        private boolean isAnomalous;
        private String anomalyReason;
        private BigDecimal threshold;
        private BigDecimal zScore;
    }
}
