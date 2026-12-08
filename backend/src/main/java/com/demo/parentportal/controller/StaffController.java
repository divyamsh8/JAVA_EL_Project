package com.demo.parentportal.controller;

import com.demo.parentportal.dto.ApiResponse;
import com.demo.parentportal.service.StaffService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/staff")
@PreAuthorize("hasAnyRole('FACULTY', 'PROCTOR', 'SUPER_ADMIN', 'DEPT_ADMIN')")
@RequiredArgsConstructor
public class StaffController {

    private final StaffService staffService;

    @GetMapping("/dashboard")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getDashboard(Authentication auth) {
        return ResponseEntity.ok(ApiResponse.ok(staffService.getStaffDashboard(auth.getName())));
    }

    @GetMapping("/mentees")
    @PreAuthorize("hasAnyRole('PROCTOR', 'SUPER_ADMIN', 'DEPT_ADMIN')")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getMentees(Authentication auth) {
        return ResponseEntity.ok(ApiResponse.ok(staffService.getMentees(auth.getName())));
    }
}
