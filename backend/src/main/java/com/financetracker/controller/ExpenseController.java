package com.financetracker.controller;

import com.financetracker.config.CurrentUserResolver;
import com.financetracker.dto.ApiResponse;
import com.financetracker.dto.ExpenseDto;
import com.financetracker.service.ExpenseService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/expenses")
public class ExpenseController {

    @Autowired private ExpenseService expenseService;
    @Autowired private CurrentUserResolver currentUserResolver;

    @PostMapping
    public ResponseEntity<ApiResponse<ExpenseDto.Response>> addExpense(
            @Valid @RequestBody ExpenseDto.Request request) {
        Long userId = currentUserResolver.getCurrentUserId();
        ExpenseDto.Response response = expenseService.addExpense(userId, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Expense added successfully", response));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<ExpenseDto.Response>>> getAllExpenses() {
        Long userId = currentUserResolver.getCurrentUserId();
        List<ExpenseDto.Response> expenses = expenseService.getAllExpenses(userId);
        return ResponseEntity.ok(ApiResponse.success(expenses));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteExpense(@PathVariable Long id) {
        Long userId = currentUserResolver.getCurrentUserId();
        expenseService.deleteExpense(id, userId);
        return ResponseEntity.ok(ApiResponse.success("Expense deleted successfully", null));
    }
}
