package com.demo.parentportal.controller;

import com.demo.parentportal.dto.ApiResponse;
import com.demo.parentportal.service.StudentInsightsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/student/insights")
@PreAuthorize("hasAnyRole('STUDENT', 'PARENT', 'SUPER_ADMIN')")
@RequiredArgsConstructor
public class StudentInsightsController {

    private final StudentInsightsService studentInsightsService;

    @GetMapping("/overview")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getOverview(
            Authentication auth, @RequestParam(required = false) Long studentId) {
        return ResponseEntity.ok(ApiResponse.ok(studentInsightsService.getOverview(auth.getName(), studentId)));
    }

    @GetMapping("/proctorship")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getProctorship(
            Authentication auth, @RequestParam(required = false) Long studentId) {
        return ResponseEntity.ok(ApiResponse.ok(studentInsightsService.getProctorship(auth.getName(), studentId)));
    }

    @GetMapping("/lesson-plan/{subjectId}")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getLessonPlan(
            Authentication auth, @PathVariable Long subjectId) {
        return ResponseEntity.ok(ApiResponse.ok(studentInsightsService.getLessonPlan(auth.getName(), subjectId)));
    }

    @GetMapping("/registration")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getRegistration(
            Authentication auth, @RequestParam(required = false) Long studentId) {
        return ResponseEntity.ok(ApiResponse.ok(studentInsightsService.getRegistration(auth.getName(), studentId)));
    }
}
