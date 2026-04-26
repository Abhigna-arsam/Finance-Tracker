package com.financetracker.service;

import com.financetracker.dto.ExpenseDto;
import com.financetracker.entity.Expense;
import com.financetracker.entity.User;
import com.financetracker.exception.ResourceNotFoundException;
import com.financetracker.exception.UnauthorizedException;
import com.financetracker.repository.ExpenseRepository;
import com.financetracker.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ExpenseService {

    @Autowired private ExpenseRepository expenseRepository;
    @Autowired private UserRepository userRepository;

    @Transactional
    public ExpenseDto.Response addExpense(Long userId, ExpenseDto.Request request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Expense expense = Expense.builder()
                .amount(request.getAmount())
                .category(request.getCategory())
                .date(request.getDate())
                .description(request.getDescription())
                .user(user)
                .build();

        Expense saved = expenseRepository.save(expense);
        return mapToResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<ExpenseDto.Response> getAllExpenses(Long userId) {
        return expenseRepository.findByUserIdOrderByDateDesc(userId)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public void deleteExpense(Long expenseId, Long userId) {
        if (!expenseRepository.existsByIdAndUserId(expenseId, userId)) {
            throw new UnauthorizedException("You do not have permission to delete this expense");
        }
        expenseRepository.deleteById(expenseId);
    }

    @Transactional(readOnly = true)
    public List<Expense> getExpenseEntities(Long userId) {
        return expenseRepository.findByUserIdOrderByDateDesc(userId);
    }

    public ExpenseDto.Response mapToResponse(Expense expense) {
        return ExpenseDto.Response.builder()
                .id(expense.getId())
                .amount(expense.getAmount())
                .category(expense.getCategory())
                .date(expense.getDate())
                .description(expense.getDescription())
                .createdAt(expense.getCreatedAt())
                .build();
    }
}
