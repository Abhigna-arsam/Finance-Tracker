package com.financetracker.service;

import com.financetracker.dto.InsightDto;
import com.financetracker.entity.Expense;
import com.financetracker.repository.ExpenseRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class InsightService {

    @Autowired private ExpenseRepository expenseRepository;

    @Transactional(readOnly = true)
    public List<InsightDto.Response> getInsights(Long userId) {
        List<Expense> expenses = expenseRepository.findByUserIdOrderByDateDesc(userId);
        if (expenses.isEmpty()) {
            return Collections.singletonList(
                    InsightDto.Response.builder()
                            .title("No expense history yet")
                            .detail("Add your first expense to receive personalized insights.")
                            .build());
        }

        LocalDate now = LocalDate.now();
        LocalDate thisMonthStart = now.withDayOfMonth(1);
        LocalDate lastMonthStart = thisMonthStart.minusMonths(1);
        LocalDate twoMonthsAgoStart = lastMonthStart.minusMonths(1);

        Map<String, BigDecimal> thisMonthTotals = new LinkedHashMap<>();
        Map<String, BigDecimal> lastMonthTotals = new LinkedHashMap<>();

        for (Expense expense : expenses) {
            if (!expense.getDate().isBefore(thisMonthStart)) {
                thisMonthTotals.merge(expense.getCategory(), expense.getAmount(), BigDecimal::add);
            } else if (!expense.getDate().isBefore(lastMonthStart)) {
                lastMonthTotals.merge(expense.getCategory(), expense.getAmount(), BigDecimal::add);
            }
        }

        List<InsightDto.Response> insights = new ArrayList<>();

        if (!thisMonthTotals.isEmpty()) {
            String topCategory = thisMonthTotals.entrySet().stream()
                    .max(Map.Entry.comparingByValue())
                    .map(Map.Entry::getKey)
                    .orElse(null);
            BigDecimal topAmount = thisMonthTotals.getOrDefault(topCategory, BigDecimal.ZERO);
            insights.add(InsightDto.Response.builder()
                    .title("Highest spending category")
                    .detail(String.format("Your highest spending category this month is %s with %s.", topCategory, formatCurrency(topAmount)))
                    .build());
        }

        if (!lastMonthTotals.isEmpty()) {
            String categoryWithLargestIncrease = null;
            BigDecimal increaseAmount = BigDecimal.ZERO;
            BigDecimal totalThisMonth = thisMonthTotals.values().stream().reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal totalLastMonth = lastMonthTotals.values().stream().reduce(BigDecimal.ZERO, BigDecimal::add);

            for (Map.Entry<String, BigDecimal> entry : thisMonthTotals.entrySet()) {
                String category = entry.getKey();
                BigDecimal current = entry.getValue();
                BigDecimal previous = lastMonthTotals.getOrDefault(category, BigDecimal.ZERO);
                BigDecimal diff = current.subtract(previous);
                if (diff.compareTo(increaseAmount) > 0) {
                    increaseAmount = diff;
                    categoryWithLargestIncrease = category;
                }
            }

            if (categoryWithLargestIncrease != null && increaseAmount.compareTo(BigDecimal.ZERO) > 0) {
                BigDecimal previous = lastMonthTotals.getOrDefault(categoryWithLargestIncrease, BigDecimal.ONE);
                BigDecimal percent = previous.compareTo(BigDecimal.ZERO) == 0
                        ? BigDecimal.valueOf(100)
                        : increaseAmount.divide(previous, 2, BigDecimal.ROUND_HALF_UP).multiply(BigDecimal.valueOf(100));
                insights.add(InsightDto.Response.builder()
                        .title("Spending increase detected")
                        .detail(String.format("You spent %s more on %s compared to last month.", formatCurrency(increaseAmount), categoryWithLargestIncrease))
                        .build());
            }

            if (totalLastMonth.compareTo(BigDecimal.ZERO) > 0) {
                BigDecimal diff = totalThisMonth.subtract(totalLastMonth);
                BigDecimal percent = diff.divide(totalLastMonth, 2, BigDecimal.ROUND_HALF_UP).multiply(BigDecimal.valueOf(100));
                if (percent.abs().compareTo(BigDecimal.valueOf(10)) >= 0) {
                    String verb = percent.compareTo(BigDecimal.ZERO) > 0 ? "more" : "less";
                    insights.add(InsightDto.Response.builder()
                            .title("Month-over-month trend")
                            .detail(String.format("Your total expense is %s %s than last month.", formatPercentage(percent.abs()), verb))
                            .build());
                }
            }
        }

        if (insights.isEmpty()) {
            insights.add(InsightDto.Response.builder()
                    .title("Keep tracking to get insights")
                    .detail("Add more expenses and your dashboard will generate smart insights.")
                    .build());
        }

        return insights;
    }

    private String formatCurrency(BigDecimal amount) {
        return "₹" + amount.setScale(0, BigDecimal.ROUND_HALF_UP).toPlainString();
    }

    private String formatPercentage(BigDecimal percent) {
        return percent.setScale(0, BigDecimal.ROUND_HALF_UP).toPlainString() + "%";
    }
}
