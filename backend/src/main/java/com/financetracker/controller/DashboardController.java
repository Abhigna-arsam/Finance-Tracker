package com.financetracker.controller;

import com.financetracker.config.CurrentUserResolver;
import com.financetracker.dto.ApiResponse;
import com.financetracker.dto.DashboardDto;
import com.financetracker.service.DashboardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    @Autowired private DashboardService dashboardService;
    @Autowired private CurrentUserResolver currentUserResolver;

    @GetMapping
    public ResponseEntity<ApiResponse<DashboardDto>> getDashboard() {
        Long userId = currentUserResolver.getCurrentUserId();
        DashboardDto dashboard = dashboardService.getDashboard(userId);
        return ResponseEntity.ok(ApiResponse.success(dashboard));
    }
}
