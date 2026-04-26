package com.financetracker.controller;

import com.financetracker.config.CurrentUserResolver;
import com.financetracker.dto.ApiResponse;
import com.financetracker.dto.IncomeDto;
import com.financetracker.service.IncomeService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/incomes")
public class IncomeController {

    @Autowired private IncomeService incomeService;
    @Autowired private CurrentUserResolver currentUserResolver;

    @PostMapping
    public ResponseEntity<ApiResponse<IncomeDto.Response>> addIncome(
            @Valid @RequestBody IncomeDto.Request request) {
        Long userId = currentUserResolver.getCurrentUserId();
        IncomeDto.Response response = incomeService.addIncome(userId, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Income added successfully", response));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<IncomeDto.Response>>> getAllIncomes() {
        Long userId = currentUserResolver.getCurrentUserId();
        List<IncomeDto.Response> incomes = incomeService.getAllIncomes(userId);
        return ResponseEntity.ok(ApiResponse.success(incomes));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteIncome(@PathVariable Long id) {
        Long userId = currentUserResolver.getCurrentUserId();
        incomeService.deleteIncome(id, userId);
        return ResponseEntity.ok(ApiResponse.success("Income deleted successfully", null));
    }
}
