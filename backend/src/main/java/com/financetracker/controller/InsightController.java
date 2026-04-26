package com.financetracker.controller;

import com.financetracker.config.CurrentUserResolver;
import com.financetracker.dto.ApiResponse;
import com.financetracker.dto.InsightDto;
import com.financetracker.service.InsightService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/insights")
public class InsightController {

    @Autowired private InsightService insightService;
    @Autowired private CurrentUserResolver currentUserResolver;

    @GetMapping
    public ResponseEntity<ApiResponse<List<InsightDto.Response>>> getInsights() {
        Long userId = currentUserResolver.getCurrentUserId();
        List<InsightDto.Response> insights = insightService.getInsights(userId);
        return ResponseEntity.ok(ApiResponse.success(insights));
    }
}
