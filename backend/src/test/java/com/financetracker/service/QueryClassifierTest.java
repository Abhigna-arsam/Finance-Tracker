package com.financetracker.service;

import com.financetracker.dto.QueryDto;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class QueryClassifierTest {

    @Test
    void shouldClassifyExpenseEducationThisMonthAsDeterministic() {
        QueryDto.ParsedIntent intent = QueryClassifier.classify("How much did I spend on education this month?");

        assertEquals("deterministic", intent.getMode());
        assertEquals("expense", intent.getType());
        assertEquals("Education", intent.getCategory());
        assertEquals("this_month", intent.getTimeRange());
    }

    @Test
    void shouldClassifyReduceExpensesAsAdvice() {
        QueryDto.ParsedIntent intent = QueryClassifier.classify("How to reduce expenses?");

        assertEquals("ai", intent.getMode());
        assertEquals("advice", intent.getType());
        assertNull(intent.getCategory());
        assertNull(intent.getTimeRange());
    }

    @Test
    void shouldClassifyOverspendingAsInsightForThisMonth() {
        QueryDto.ParsedIntent intent = QueryClassifier.classify("Am I spending too much?");

        assertEquals("ai", intent.getMode());
        assertEquals("insight", intent.getType());
        assertNull(intent.getCategory());
        assertEquals("this_month", intent.getTimeRange());
    }

    @Test
    void shouldClassifySalaryQueryAsDeterministicIncome() {
        QueryDto.ParsedIntent intent = QueryClassifier.classify("What is my total salary this month?");

        assertEquals("deterministic", intent.getMode());
        assertEquals("income", intent.getType());
        assertEquals("Salary", intent.getCategory());
        assertEquals("this_month", intent.getTimeRange());
    }
}
