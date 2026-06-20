package com.flowforge.controller;

import com.flowforge.dto.response.AnalyticsResponse;
import com.flowforge.dto.response.ApiResponse;
import com.flowforge.service.AnalyticsService;
import com.flowforge.util.SecurityUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/analytics")
@RequiredArgsConstructor
@Tag(name = "Analytics")
@SecurityRequirement(name = "bearerAuth")
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    @GetMapping("/dashboard")
    @Operation(summary = "Personal/role-scoped dashboard analytics")
    public ResponseEntity<ApiResponse<AnalyticsResponse>> getDashboard() {
        return ResponseEntity.ok(ApiResponse.success(
                analyticsService.getDashboardAnalytics(SecurityUtils.getCurrentUser())));
    }

    @GetMapping("/team")
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    @Operation(summary = "Team productivity analytics (MANAGER/ADMIN)")
    public ResponseEntity<ApiResponse<AnalyticsResponse>> getTeam() {
        return ResponseEntity.ok(ApiResponse.success(
                analyticsService.getTeamAnalytics(SecurityUtils.getCurrentUser())));
    }
}
