package com.financetracker.controller;

import com.financetracker.config.CurrentUserResolver;
import com.financetracker.dto.ApiResponse;
import com.financetracker.dto.AnomalyDto;
import com.financetracker.service.AnomalyDetectionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/anomalies")
public class AnomalyController {

    @Autowired private AnomalyDetectionService anomalyDetectionService;
    @Autowired private CurrentUserResolver currentUserResolver;

    @GetMapping
    public ResponseEntity<ApiResponse<List<AnomalyDto.Response>>> getAnomalies() {
        Long userId = currentUserResolver.getCurrentUserId();
        List<AnomalyDto.Response> anomalies = anomalyDetectionService.getAnomalies(userId);
        return ResponseEntity.ok(ApiResponse.success(anomalies));
    }

    @PostMapping("/{id}/feedback")
    public ResponseEntity<ApiResponse<Void>> submitFeedback(@PathVariable("id") Long expenseId) {
        Long userId = currentUserResolver.getCurrentUserId();
        anomalyDetectionService.submitFeedback(expenseId, userId);
        return ResponseEntity.ok(ApiResponse.success("Feedback recorded", null));
    }
}
