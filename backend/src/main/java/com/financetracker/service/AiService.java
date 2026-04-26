package com.financetracker.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Map;

@Service
public class AiService {

    @Value("${gemini.api.enabled:true}")
    private boolean aiEnabled;

    @Value("${gemini.api.key:}")
    private String apiKey;

    @Value("${gemini.api.url:}")
    private String apiUrl;

    private static final ObjectMapper MAPPER = new ObjectMapper();
    private static final HttpClient CLIENT = HttpClient.newHttpClient();

    public String generateAiResponse(String query, Map<String, Object> financialData) {
        if (!aiEnabled) {
            return getFallbackResponse(financialData);
        }

        if (apiKey == null || apiKey.isEmpty() || apiUrl == null || apiUrl.isEmpty()) {
            return getFallbackResponse(financialData);
        }

        try {
            // Build the prompt for Gemini
            String prompt = buildPrompt(query, financialData);

            // Gemini API expects this format
            Map<String, Object> requestBody = Map.of(
                "contents", java.util.List.of(
                    Map.of("parts", java.util.List.of(
                        Map.of("text", prompt)
                    ))
                )
            );

            String jsonPayload = MAPPER.writeValueAsString(requestBody);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(apiUrl + "?key=" + apiKey))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(jsonPayload))
                    .build();

            HttpResponse<String> response = CLIENT.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                JsonNode node = MAPPER.readTree(response.body());
                String aiResponse = node.path("candidates").get(0).path("content").path("parts").get(0).path("text").asText("");
                if (!aiResponse.isEmpty()) {
                    return aiResponse.trim();
                } else {
                    return getFallbackResponse(financialData);
                }
            } else if (response.statusCode() == 404) {
                return "AI model not found. Please check your Gemini API configuration.";
            } else if (response.statusCode() == 403) {
                return "AI API access denied. Please check your API key permissions.";
            } else if (response.statusCode() == 429) {
                return "AI service rate limit exceeded. Please try again later.";
            } else {
                return getFallbackResponse(financialData);
            }
        } catch (IOException | InterruptedException e) {
            Thread.currentThread().interrupt();
            return "AI service unavailable. Please try again.";
        }
    }

    private String buildPrompt(String query, Map<String, Object> financialData) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("You are a financial assistant for a Personal Finance Tracker.\n\n");
        prompt.append("CRITICAL RULES:\n");
        prompt.append("1. DO NOT assume meanings of numbers\n");
        prompt.append("2. USE ONLY provided labeled data\n");
        prompt.append("3. DO NOT guess missing values\n");
        prompt.append("4. Keep answer short and practical\n\n");

        prompt.append("DATA DEFINITIONS:\n");
        prompt.append("- totalIncome → total earned\n");
        prompt.append("- totalExpense → total spent\n");
        prompt.append("- categoryBreakdown → category-wise spending\n\n");

        prompt.append("LOGIC:\n");
        prompt.append("Case 1: If BOTH totalIncome AND totalExpense exist → Give savings suggestions\n");
        prompt.append("Case 2: If ONLY totalExpense exists → Give expense reduction suggestions\n");
        prompt.append("Case 3: If categoryBreakdown exists → Mention highest spending category\n");
        prompt.append("Case 4: If NO useful data → Say 'Not enough data to give suggestions'\n\n");

        prompt.append("USER DATA:\n");
        if (financialData.containsKey("totalIncome")) {
            prompt.append("totalIncome: ₹").append(financialData.get("totalIncome")).append("\n");
        }
        if (financialData.containsKey("totalExpense")) {
            prompt.append("totalExpense: ₹").append(financialData.get("totalExpense")).append("\n");
        }
        if (financialData.containsKey("categoryBreakdown")) {
            prompt.append("categoryBreakdown:\n");
            @SuppressWarnings("unchecked")
            Map<String, BigDecimal> breakdown = (Map<String, BigDecimal>) financialData.get("categoryBreakdown");
            for (Map.Entry<String, BigDecimal> entry : breakdown.entrySet()) {
                prompt.append(entry.getKey()).append(": ₹").append(entry.getValue()).append("\n");
            }
        }
        prompt.append("\n");

        prompt.append("USER QUESTION:\n");
        prompt.append(query).append("\n\n");

        prompt.append("RESPONSE STYLE:\n");
        prompt.append("- 1–2 lines\n");
        prompt.append("- Practical\n");
        prompt.append("- No numbers unless provided\n");
        prompt.append("- No JSON");

        return prompt.toString();
    }

    private String getFallbackResponse(Map<String, Object> financialData) {
        BigDecimal totalIncome = (BigDecimal) financialData.get("totalIncome");
        BigDecimal totalExpense = (BigDecimal) financialData.get("totalExpense");
        @SuppressWarnings("unchecked")
        Map<String, BigDecimal> categoryBreakdown = (Map<String, BigDecimal>) financialData.get("categoryBreakdown");

        // Find highest spending category if available
        String topCategory = null;
        if (categoryBreakdown != null && !categoryBreakdown.isEmpty()) {
            Map.Entry<String, BigDecimal> topEntry = categoryBreakdown.entrySet().stream()
                    .max(Map.Entry.comparingByValue())
                    .orElse(null);
            if (topEntry != null) {
                topCategory = topEntry.getKey();
            }
        }

        // Case 1: Both totalIncome and totalExpense exist - compare them
        if (totalIncome != null && totalExpense != null) {
            BigDecimal savings = totalIncome.subtract(totalExpense);
            String comparison = "Your expenses are higher than income";
            if (savings.compareTo(BigDecimal.ZERO) > 0) {
                comparison = "You have positive savings";
            }

            if (topCategory != null) {
                return comparison + ". Your highest spending is on " + topCategory + ".";
            } else {
                return comparison + ". Track expenses by category for better insights.";
            }
        }

        // Case 2: categoryBreakdown exists - mention highest category
        if (topCategory != null) {
            return "Your highest spending is on " + topCategory + ". Consider reducing this category.";
        }

        // Case 3: Only expense exists - suggest reducing top category (but we need category data)
        if (totalExpense != null) {
            if (topCategory != null) {
                return "Your highest spending is on " + topCategory + ". Focus on reducing this expense.";
            } else {
                return "Track expenses by category to identify areas for reduction.";
            }
        }

        // Case 4: No useful data
        return "Not enough data to give suggestions";
    }
}