package com.financetracker.service;

import com.financetracker.dto.QueryDto;

import java.util.Locale;

public class QueryClassifier {

    public static QueryDto.ParsedIntent classify(String query) {
        String normalized = query == null ? "" : query.toLowerCase(Locale.ENGLISH).trim();

        String type = determineType(normalized);
        String timeRange = determineTimeRange(normalized);
        String category = determineCategory(normalized);
        if ("insight" .equals(type) && timeRange == null) {
            timeRange = "this_month";
        }

        return QueryDto.ParsedIntent.builder()
                .mode(determineMode(normalized, type))
                .type(type)
                .category(category)
                .timeRange(timeRange)
                .build();
    }

    public static QueryDto.ParsedIntent merge(QueryDto.ParsedIntent parsed, QueryDto.ParsedIntent fallback) {
        if (parsed == null) {
            return fallback;
        }
        if (fallback == null) {
            return parsed;
        }

        if (parsed.getMode() == null) {
            parsed.setMode(fallback.getMode());
        }
        if (parsed.getType() == null) {
            parsed.setType(fallback.getType());
        }
        if (parsed.getCategory() == null) {
            parsed.setCategory(fallback.getCategory());
        }
        if (parsed.getTimeRange() == null) {
            parsed.setTimeRange(fallback.getTimeRange());
        }
        return parsed;
    }

    private static String determineMode(String normalizedQuery, String type) {
        if ("advice".equals(type) || "insight".equals(type)) {
            return "ai";
        }
        if (containsAny(normalizedQuery, "how much", "total", "spent", "earned", "earned", "balance", "income", "spend")) {
            return "deterministic";
        }
        if (containsAny(normalizedQuery, "how to", "advice", "suggest", "tips", "recommend", "save money", "should i", "what should")) {
            return "ai";
        }
        if ("expense" .equals(type) || "income" .equals(type)) {
            return "deterministic";
        }
        return "ai";
    }

    private static String determineType(String normalizedQuery) {
        if (isAdviceQuery(normalizedQuery)) {
            return "advice";
        }
        if (isInsightQuery(normalizedQuery)) {
            return "insight";
        }
        if (containsAny(normalizedQuery, "spend", "spent", "expense", "expenses", "spending", "bill", "bills", "purchase")) {
            return "expense";
        }
        if (containsAny(normalizedQuery, "income", "earned", "earn", "salary", "freelance", "bonus", "business", "investment", "investments", "rental", "gift")) {
            return "income";
        }
        return "unknown";
    }

    private static boolean isAdviceQuery(String normalizedQuery) {
        return containsAny(normalizedQuery, "how to", "advice", "suggest", "tips", "recommend", "save money", "reduce expenses");
    }

    private static boolean isInsightQuery(String normalizedQuery) {
        return containsAny(normalizedQuery, "am i", "overspending", "too much", "tell me about", "insight", "analysis", "am i spending");
    }

    private static String determineTimeRange(String normalizedQuery) {
        if (normalizedQuery.contains("last month")) {
            return "last_month";
        }
        if (normalizedQuery.contains("this month")) {
            return "this_month";
        }
        if (normalizedQuery.contains("this year")) {
            return "this_year";
        }
        return null;
    }

    private static String determineCategory(String normalizedQuery) {
        if (containsAny(normalizedQuery, "food", "restaurant")) {
            return "Food & Dining";
        }
        if (containsAny(normalizedQuery, "transport", "cab")) {
            return "Transportation";
        }
        if (containsAny(normalizedQuery, "shopping")) {
            return "Shopping";
        }
        if (containsAny(normalizedQuery, "entertainment")) {
            return "Entertainment";
        }
        if (containsAny(normalizedQuery, "health", "healthcare")) {
            return "Healthcare";
        }
        if (containsAny(normalizedQuery, "education", "fees", "college")) {
            return "Education";
        }
        if (containsAny(normalizedQuery, "utilities")) {
            return "Utilities";
        }
        if (containsAny(normalizedQuery, "rent")) {
            return "Rent & Housing";
        }
        if (containsAny(normalizedQuery, "trip")) {
            return "Travel";
        }
        if (containsAny(normalizedQuery, "fitness")) {
            return "Fitness";
        }
        if (containsAny(normalizedQuery, "personal care", "personal")) {
            return "Personal Care";
        }
        if (containsAny(normalizedQuery, "salary")) {
            return "Salary";
        }
        if (containsAny(normalizedQuery, "freelance")) {
            return "Freelance";
        }
        if (containsAny(normalizedQuery, "business")) {
            return "Business";
        }
        if (containsAny(normalizedQuery, "investment", "investments")) {
            return "Investments";
        }
        if (containsAny(normalizedQuery, "rental")) {
            return "Rental Income";
        }
        if (containsAny(normalizedQuery, "side hustle", "side-hustle")) {
            return "Side Hustle";
        }
        if (containsAny(normalizedQuery, "bonus")) {
            return "Bonus";
        }
        if (containsAny(normalizedQuery, "gift")) {
            return "Gift";
        }
        if (containsAny(normalizedQuery, "other")) {
            return "Other";
        }
        return null;
    }

    private static boolean containsAny(String normalizedQuery, String... terms) {
        for (String term : terms) {
            if (normalizedQuery.contains(term)) {
                return true;
            }
        }
        return false;
    }
}
