package com.financetracker.service;

import com.financetracker.dto.QueryDto;
import com.financetracker.entity.Expense;
import com.financetracker.repository.ExpenseRepository;
import com.financetracker.repository.IncomeRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class QueryServiceTest {

    @Mock
    private ExpenseRepository expenseRepository;

    @Mock
    private IncomeRepository incomeRepository;

    @Mock
    private AiService aiService;

    @InjectMocks
    private QueryService queryService;

    @Test
    void shouldReturnEducationExpenseTotalForThisMonth() {
        when(expenseRepository.sumAmountByUserIdAndCategoryBetweenDates(anyLong(), eq("Education"), any(), any()))
                .thenReturn(new BigDecimal("4400"));

        QueryDto.Request request = QueryDto.Request.builder()
                .query("How much did I spend on education this month?")
                .build();

        QueryDto.Response response = queryService.handleQuery(1L, request);

        assertEquals("You spent ₹4400.00 on Education this month.", response.getAnswer());
        QueryDto.ParsedIntent intent = (QueryDto.ParsedIntent) response.getIntent();
        assertEquals("deterministic", intent.getMode());
        assertEquals("expense", intent.getType());
        assertEquals("Education", intent.getCategory());
    }

    @Test
    void shouldGenerateAiAdviceForSavingsQuery() {
        when(incomeRepository.sumAmountByUserIdBetweenDates(anyLong(), any(), any()))
                .thenReturn(new BigDecimal("10000"));
        when(expenseRepository.sumAmountByUserIdBetweenDates(anyLong(), any(), any()))
                .thenReturn(new BigDecimal("8000"));

        Expense expense = Expense.builder()
                .id(1L)
                .amount(new BigDecimal("4000"))
                .category("Education")
                .date(LocalDate.now())
                .build();
        when(expenseRepository.findByUserIdOrderByDateDesc(anyLong()))
                .thenReturn(List.of(expense));
        when(aiService.generateAiResponse(any(), any()))
                .thenReturn("In this month you earned ₹10000.00 and spent ₹8000.00. Your highest spending category is Education with ₹4000.00. Cutting it by about 10% could save you around ₹400.");

        QueryDto.Request request = QueryDto.Request.builder()
                .query("Give me suggestions to save income this month?")
                .build();

        QueryDto.Response response = queryService.handleQuery(1L, request);

        assertEquals("In this month you earned ₹10000.00 and spent ₹8000.00. Your highest spending category is Education with ₹4000.00. Cutting it by about 10% could save you around ₹400.", response.getAnswer());
        QueryDto.ParsedIntent intent2 = (QueryDto.ParsedIntent) response.getIntent();
        assertEquals("ai", intent2.getMode());
        assertEquals("advice", intent2.getType());
    }
}
