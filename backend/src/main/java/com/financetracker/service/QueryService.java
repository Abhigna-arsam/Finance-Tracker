package com.financetracker.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.financetracker.dto.QueryDto;
import com.financetracker.entity.Expense;
import com.financetracker.entity.Income;
import com.financetracker.exception.ResourceNotFoundException;
import com.financetracker.repository.ExpenseRepository;
import com.financetracker.repository.IncomeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.LocalDate;
import java.util.Locale;
import java.util.Map;

@Service
public class QueryService {

    @Autowired private ExpenseRepository expenseRepository;
    @Autowired private IncomeRepository incomeRepository;
    @Autowired private AiService aiService;

    private static final ObjectMapper MAPPER = new ObjectMapper();

    @Transactional(readOnly = true)
    public QueryDto.Response handleQuery(Long userId, QueryDto.Request request) {
        QueryDto.ParsedIntent intent = parseIntent(request.getQuery());
        if (intent == null || intent.getType() == null) {
            return QueryDto.Response.builder()
                    .question(request.getQuery())
                    .answer("I couldn't understand that query. Try asking about spending, income, or time-based totals.")
                    .intent(null)
                    .build();
        }

        if ("ai".equalsIgnoreCase(intent.getMode())) {
            Map<String, Object> financialData = fetchFinancialSummary(userId, intent);
            String answer = aiService.generateAiResponse(request.getQuery(), financialData);
            return QueryDto.Response.builder()
                    .question(request.getQuery())
                    .answer(answer)
                    .intent(intent)
                    .build();
        }

        BigDecimal result = computeResult(userId, intent);
        String answer = formatAnswer(intent, result);

        return QueryDto.Response.builder()
                .question(request.getQuery())
                .answer(answer)
                .intent(intent)
                .build();
    }

    private QueryDto.ParsedIntent parseIntent(String query) {
        QueryDto.ParsedIntent fallback = QueryClassifier.classify(query);
        String apiKey = System.getenv("GEMINI_API_KEY");
        String apiUrl = System.getenv("GEMINI_API_URL");

        if (apiKey != null && apiUrl != null) {
            try {
                HttpClient client = HttpClient.newHttpClient();
                String payload = MAPPER.writeValueAsString(
                        MAPPER.createObjectNode()
                                .put("query", query)
                                .put("mode", "intent_parsing")
                );
                HttpRequest httpRequest = HttpRequest.newBuilder()
                        .uri(URI.create(apiUrl))
                        .header("Content-Type", "application/json")
                        .header("Authorization", "Bearer " + apiKey)
                        .POST(HttpRequest.BodyPublishers.ofString(payload))
                        .build();

                HttpResponse<String> response = client.send(httpRequest, HttpResponse.BodyHandlers.ofString());
                if (response.statusCode() == 200) {
                    JsonNode node = MAPPER.readTree(response.body());
                    QueryDto.ParsedIntent parsed = MAPPER.treeToValue(node.path("intent"), QueryDto.ParsedIntent.class);
                    return QueryClassifier.merge(parsed, fallback);
                }
            } catch (IOException | InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }

        return fallback;
    }

    private BigDecimal computeResult(Long userId, QueryDto.ParsedIntent intent) {
        LocalDate[] range = getDateRange(intent.getTimeRange());
        LocalDate start = range[0];
        LocalDate end = range[1];

        if ("income" .equalsIgnoreCase(intent.getType())) {
            if (intent.getCategory() != null) {
                return incomeRepository.sumAmountByUserIdAndSourceBetweenDates(userId, intent.getCategory(), start, end);
            }
            return incomeRepository.sumAmountByUserIdBetweenDates(userId, start, end);
        }

        if ("balance".equalsIgnoreCase(intent.getType())) {
            BigDecimal incomeTotal = incomeRepository.sumAmountByUserIdBetweenDates(userId, start, end);
            BigDecimal expenseTotal = expenseRepository.sumAmountByUserIdBetweenDates(userId, start, end);
            return incomeTotal.subtract(expenseTotal);
        }

        if (intent.getCategory() != null) {
            return expenseRepository.sumAmountByUserIdAndCategoryBetweenDates(userId, intent.getCategory(), start, end);
        }
        return expenseRepository.sumAmountByUserIdBetweenDates(userId, start, end);
    }

    private LocalDate[] getDateRange(String timeRange) {
        LocalDate today = LocalDate.now();

        switch (timeRange) {
            case "today":
                return new LocalDate[]{today, today};
            case "this_month":
                LocalDate monthStart = today.withDayOfMonth(1);
                return new LocalDate[]{monthStart, today};
            case "this_year":
                LocalDate yearStart = today.withDayOfYear(1);
                return new LocalDate[]{yearStart, today};
            default:
            case "last_month":
                LocalDate firstOfLastMonth = today.minusMonths(1).withDayOfMonth(1);
                LocalDate lastOfLastMonth = firstOfLastMonth.withDayOfMonth(firstOfLastMonth.lengthOfMonth());
                return new LocalDate[]{firstOfLastMonth, lastOfLastMonth};
        }
    }

    private String formatAnswer(QueryDto.ParsedIntent intent, BigDecimal result) {
        if (result == null) {
            return "No matching financial data was found for that query.";
        }
        String prefix = intent.getType().equalsIgnoreCase("expense") ? "You spent " : intent.getType().equalsIgnoreCase("income") ? "You earned " : "Your balance is ";
        String categorySuffix = intent.getCategory() != null ? " on " + intent.getCategory() : "";
        String timeSuffix = interpretTimeRange(intent.getTimeRange());
        return String.format("%s₹%s%s%s.", prefix, result.setScale(2, RoundingMode.HALF_UP).toPlainString(), categorySuffix, timeSuffix);
    }

    private Map<String, Object> fetchFinancialSummary(Long userId, QueryDto.ParsedIntent intent) {
        String effectiveTimeRange = intent.getTimeRange() == null ? "this_month" : intent.getTimeRange();
        LocalDate[] range = getDateRange(effectiveTimeRange);

        BigDecimal totalIncome = incomeRepository.sumAmountByUserIdBetweenDates(userId, range[0], range[1]);
        BigDecimal totalExpense = expenseRepository.sumAmountByUserIdBetweenDates(userId, range[0], range[1]);

        Map<String, BigDecimal> categoryBreakdown = new java.util.LinkedHashMap<>();
        for (Expense expense : expenseRepository.findByUserIdOrderByDateDesc(userId)) {
            if (!expense.getDate().isBefore(range[0]) && !expense.getDate().isAfter(range[1])) {
                categoryBreakdown.merge(expense.getCategory(), expense.getAmount(), BigDecimal::add);
            }
        }

        return Map.of(
                "totalIncome", totalIncome,
                "totalExpense", totalExpense,
                "categoryBreakdown", categoryBreakdown
        );
    }

    private String interpretTimeRange(String timeRange) {
        switch (timeRange) {
            case "today": return " today";
            case "this_month": return " this month";
            case "this_year": return " this year";
            case "last_month": return " last month";
            default: return "";
        }
    }
}
