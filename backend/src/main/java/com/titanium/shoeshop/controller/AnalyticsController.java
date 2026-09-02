package com.titanium.shoeshop.controller;

import com.titanium.shoeshop.dto.AnalyticsResponse;
import com.titanium.shoeshop.service.AnalyticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/admin/analytics")
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    @GetMapping
    public ResponseEntity<AnalyticsResponse> getAnalytics(
            @org.springframework.web.bind.annotation.RequestParam(required = false, defaultValue = "today") String period,
            @org.springframework.web.bind.annotation.RequestParam(required = false) String startDate,
            @org.springframework.web.bind.annotation.RequestParam(required = false) String endDate
    ) {
        return ResponseEntity.ok(analyticsService.getAnalyticsData(period, startDate, endDate));
    }
}
