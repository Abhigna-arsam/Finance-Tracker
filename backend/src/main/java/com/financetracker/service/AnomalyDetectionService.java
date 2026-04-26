package com.financetracker.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.financetracker.dto.AnomalyDto;
import com.financetracker.entity.AnomalyThreshold;
import com.financetracker.entity.Expense;
import com.financetracker.entity.User;
import com.financetracker.entity.UserFeedback;
import com.financetracker.exception.ResourceNotFoundException;
import com.financetracker.repository.AnomalyThresholdRepository;
import com.financetracker.repository.ExpenseRepository;
import com.financetracker.repository.UserFeedbackRepository;
import com.financetracker.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class AnomalyDetectionService {

    private static final BigDecimal DEFAULT_THRESHOLD = BigDecimal.valueOf(2.5);
    private static final BigDecimal THRESHOLD_INCREMENT = BigDecimal.valueOf(0.25);

    @Autowired private ExpenseRepository expenseRepository;
    @Autowired private UserRepository userRepository;
    @Autowired private AnomalyThresholdRepository anomalyThresholdRepository;
    @Autowired private UserFeedbackRepository userFeedbackRepository;

    @Transactional(readOnly = true)
    public List<AnomalyDto.Response> getAnomalies(Long userId) {
        List<Expense> expenses = expenseRepository.findByUserIdOrderByDateDesc(userId);
        return computeAnomalyResponses(userId, expenses);
    }

    @Transactional(readOnly = true)
    public Map<Long, AnomalyDto.Response> getAnomalyMap(Long userId, List<Expense> expenses) {
        return computeAnomalyResponses(userId, expenses).stream()
                .collect(Collectors.toMap(AnomalyDto.Response::getExpenseId, response -> response));
    }

    @Transactional
    public void submitFeedback(Long expenseId, Long userId) {
        Expense expense = expenseRepository.findById(expenseId)
                .orElseThrow(() -> new ResourceNotFoundException("Expense not found"));

        if (!expense.getUser().getId().equals(userId)) {
            throw new ResourceNotFoundException("Expense does not belong to user");
        }

        User user = expense.getUser();
        UserFeedback feedback = UserFeedback.builder()
                .user(user)
                .expense(expense)
                .feedbackType("NORMAL")
                .build();
        userFeedbackRepository.save(feedback);

        AnomalyThreshold threshold = anomalyThresholdRepository
                .findByUserAndCategory(user, expense.getCategory())
                .orElse(AnomalyThreshold.builder()
                        .user(user)
                        .category(expense.getCategory())
                        .threshold(DEFAULT_THRESHOLD)
                        .build());

        threshold.setThreshold(threshold.getThreshold().add(THRESHOLD_INCREMENT));
        threshold.setUpdatedAt(LocalDateTime.now());
        anomalyThresholdRepository.save(threshold);
    }

    private List<AnomalyDto.Response> computeAnomalyResponses(Long userId, List<Expense> expenses) {
        Map<String, List<Expense>> byCategory = expenses.stream()
                .collect(Collectors.groupingBy(Expense::getCategory));

        List<AnomalyDto.Response> results = new ArrayList<>();
        for (Map.Entry<String, List<Expense>> entry : byCategory.entrySet()) {
            String category = entry.getKey();
            List<Expense> categoryExpenses = entry.getValue();

            if (categoryExpenses.size() < 2) {
                categoryExpenses.forEach(expense -> results.add(buildResponse(expense, false, null, getThreshold(userId, category), null)));
                continue;
            }

            BigDecimal mean = calculateMean(categoryExpenses);
            BigDecimal stdDev = calculateStandardDeviation(categoryExpenses, mean);
            BigDecimal threshold = getThreshold(userId, category);

            categoryExpenses.forEach(expense -> {
                boolean anomalous = stdDev.compareTo(BigDecimal.ZERO) > 0 && isAnomaly(expense.getAmount(), mean, stdDev, threshold);
                BigDecimal zScore = stdDev.compareTo(BigDecimal.ZERO) > 0 ? calculateZScore(expense.getAmount(), mean, stdDev) : null;
                String reason = anomalous ? buildReason(expense.getAmount(), mean, zScore, category) : null;
                results.add(buildResponse(expense, anomalous, reason, threshold, zScore));
            });
        }
        return results;
    }

    private AnomalyDto.Response buildResponse(Expense expense, boolean anomalous, String reason, BigDecimal threshold, BigDecimal zScore) {
        return AnomalyDto.Response.builder()
                .expenseId(expense.getId())
                .amount(expense.getAmount())
                .category(expense.getCategory())
                .date(expense.getDate())
                .description(expense.getDescription())
                .isAnomalous(anomalous)
                .anomalyReason(reason)
                .threshold(threshold)
                .zScore(zScore)
                .build();
    }

    private boolean isAnomaly(BigDecimal amount, BigDecimal mean, BigDecimal stdDev, BigDecimal threshold) {
        return calculateZScore(amount, mean, stdDev).compareTo(threshold) > 0;
    }

    private BigDecimal calculateMean(List<Expense> expenses) {
        BigDecimal sum = expenses.stream()
                .map(Expense::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return sum.divide(BigDecimal.valueOf(expenses.size()), 8, RoundingMode.HALF_UP);
    }

    private BigDecimal calculateStandardDeviation(List<Expense> expenses, BigDecimal mean) {
        BigDecimal variance = expenses.stream()
                .map(expense -> expense.getAmount().subtract(mean).pow(2))
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .divide(BigDecimal.valueOf(expenses.size() - 1), 8, RoundingMode.HALF_UP);
        return BigDecimal.valueOf(Math.sqrt(variance.doubleValue())).setScale(8, RoundingMode.HALF_UP);
    }

    private BigDecimal calculateZScore(BigDecimal amount, BigDecimal mean, BigDecimal stdDev) {
        return amount.subtract(mean).divide(stdDev, 8, RoundingMode.HALF_UP).abs();
    }

    private String buildReason(BigDecimal amount, BigDecimal mean, BigDecimal zScore, String category) {
        return String.format("Amount is %s standard deviations away from the average %s spend", zScore.setScale(2, RoundingMode.HALF_UP), category);
    }

    private BigDecimal getThreshold(Long userId, String category) {
        return userRepository.findById(userId)
                .flatMap(user -> anomalyThresholdRepository.findByUserAndCategory(user, category))
                .map(AnomalyThreshold::getThreshold)
                .orElse(DEFAULT_THRESHOLD);
    }
}
