package com.demo.parentportal.controller;

import com.demo.parentportal.dto.ApiResponse;
import com.demo.parentportal.service.AnalyticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/analytics")
@RequiredArgsConstructor
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    @GetMapping("/staff")
    @PreAuthorize("hasAnyRole('FACULTY', 'PROCTOR', 'SUPER_ADMIN', 'DEPT_ADMIN')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getStaffAnalytics(Authentication auth) {
        return ResponseEntity.ok(ApiResponse.ok(analyticsService.getStaffAnalytics(auth.getName())));
    }

    @GetMapping("/admin")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'DEPT_ADMIN')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getAdminAnalytics(Authentication auth) {
        return ResponseEntity.ok(ApiResponse.ok(analyticsService.getAdminAnalytics(auth.getName())));
    }
}
