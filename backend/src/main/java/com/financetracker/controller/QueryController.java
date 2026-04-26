package com.financetracker.controller;

import com.financetracker.config.CurrentUserResolver;
import com.financetracker.dto.ApiResponse;
import com.financetracker.dto.QueryDto;
import com.financetracker.service.QueryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/query")
public class QueryController {

    @Autowired private QueryService queryService;
    @Autowired private CurrentUserResolver currentUserResolver;

    @PostMapping
    public ResponseEntity<ApiResponse<QueryDto.Response>> query(@RequestBody QueryDto.Request request) {
        Long userId = currentUserResolver.getCurrentUserId();
        QueryDto.Response response = queryService.handleQuery(userId, request);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
}
