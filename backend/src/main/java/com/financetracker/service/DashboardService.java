package com.financetracker.service;

import com.financetracker.dto.DashboardDto;
import com.financetracker.dto.ExpenseDto;
import com.financetracker.dto.IncomeDto;
import com.financetracker.repository.ExpenseRepository;
import com.financetracker.repository.IncomeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class DashboardService {

    @Autowired private IncomeRepository incomeRepository;
    @Autowired private ExpenseRepository expenseRepository;
    @Autowired private IncomeService incomeService;
    @Autowired private ExpenseService expenseService;

    @Transactional(readOnly = true)
    public DashboardDto getDashboard(Long userId) {
        BigDecimal totalIncome = incomeRepository.sumAmountByUserId(userId);
        BigDecimal totalExpense = expenseRepository.sumAmountByUserId(userId);
        BigDecimal totalBalance = totalIncome.subtract(totalExpense);

        // Recent transactions (last 5 each)
        List<IncomeDto.Response> recentIncomes = incomeRepository
                .findTop5ByUserIdOrderByDateDesc(userId)
                .stream()
                .map(incomeService::mapToResponse)
                .collect(Collectors.toList());

        List<ExpenseDto.Response> recentExpenses = expenseRepository
                .findTop5ByUserIdOrderByDateDesc(userId)
                .stream()
                .map(expenseService::mapToResponse)
                .collect(Collectors.toList());

        // Expense by category
        Map<String, BigDecimal> expenseByCategory = new LinkedHashMap<>();
        expenseRepository.findExpenseByCategory(userId).forEach(row ->
                expenseByCategory.put((String) row[0], (BigDecimal) row[1])
        );

        // Monthly data (last 6 months)
        LocalDate sixMonthsAgo = LocalDate.now().minusMonths(5).withDayOfMonth(1);
        Map<String, BigDecimal> monthlyIncome = new LinkedHashMap<>();
        Map<String, BigDecimal> monthlyExpense = new LinkedHashMap<>();

        incomeRepository.findMonthlyIncomeByUserId(userId, sixMonthsAgo).forEach(row ->
                monthlyIncome.put((String) row[0], (BigDecimal) row[1])
        );
        expenseRepository.findMonthlyExpenseByUserId(userId, sixMonthsAgo).forEach(row ->
                monthlyExpense.put((String) row[0], (BigDecimal) row[1])
        );

        // Build last 6 months list (fill gaps with 0)
        List<DashboardDto.MonthlyData> monthlyData = new ArrayList<>();
        for (int i = 5; i >= 0; i--) {
            LocalDate month = LocalDate.now().minusMonths(i).withDayOfMonth(1);
            String key = month.format(DateTimeFormatter.ofPattern("yyyy-MM"));
            String label = month.format(DateTimeFormatter.ofPattern("MMM yyyy"));
            monthlyData.add(DashboardDto.MonthlyData.builder()
                    .month(label)
                    .income(monthlyIncome.getOrDefault(key, BigDecimal.ZERO))
                    .expense(monthlyExpense.getOrDefault(key, BigDecimal.ZERO))
                    .build());
        }

        return DashboardDto.builder()
                .totalBalance(totalBalance)
                .totalIncome(totalIncome)
                .totalExpense(totalExpense)
                .recentIncomes(recentIncomes)
                .recentExpenses(recentExpenses)
                .expenseByCategory(expenseByCategory)
                .monthlyData(monthlyData)
                .build();
    }
}
