package com.flowforge.controller;

import com.flowforge.dto.request.SystemSettingRequest;
import com.flowforge.dto.request.UpdateUserRoleRequest;
import com.flowforge.dto.response.AnalyticsResponse;
import com.flowforge.dto.response.ApiResponse;
import com.flowforge.dto.response.AuditLogResponse;
import com.flowforge.dto.response.PageResponse;
import com.flowforge.dto.response.UserResponse;
import com.flowforge.service.AdminService;
import com.flowforge.service.AuditService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.flowforge.util.SecurityUtils;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
@Tag(name = "Admin")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final AdminService adminService;
    private final AuditService auditService;

    @GetMapping("/users")
    @Operation(summary = "List all users (ADMIN)")
    public ResponseEntity<ApiResponse<List<UserResponse>>> listUsers() {
        return ResponseEntity.ok(ApiResponse.success(adminService.listAllUsers()));
    }

    @PatchMapping("/users/{id}/role")
    @Operation(summary = "Promote/demote between EMPLOYEE and MANAGER (ADMIN)")
    public ResponseEntity<ApiResponse<UserResponse>> updateRole(
            @PathVariable Long id, @Valid @RequestBody UpdateUserRoleRequest request) {
        return ResponseEntity.ok(ApiResponse.success(
                adminService.updateUserRole(id, request, SecurityUtils.getCurrentUser())));
    }

    @PatchMapping("/users/{id}/suspend")
    @Operation(summary = "Suspend user account (ADMIN)")
    public ResponseEntity<ApiResponse<UserResponse>> suspend(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(
                adminService.setUserActive(id, false, SecurityUtils.getCurrentUser())));
    }

    @PatchMapping("/users/{id}/activate")
    @Operation(summary = "Reactivate user account (ADMIN)")
    public ResponseEntity<ApiResponse<UserResponse>> activate(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(
                adminService.setUserActive(id, true, SecurityUtils.getCurrentUser())));
    }

    @GetMapping("/audit-logs")
    @Operation(summary = "View audit logs (ADMIN)")
    public ResponseEntity<ApiResponse<PageResponse<AuditLogResponse>>> auditLogs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        var pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        return ResponseEntity.ok(ApiResponse.success(auditService.getLogs(pageable)));
    }

    @GetMapping("/analytics/platform")
    @Operation(summary = "Platform-wide analytics (ADMIN)")
    public ResponseEntity<ApiResponse<AnalyticsResponse>> platformAnalytics() {
        return ResponseEntity.ok(ApiResponse.success(adminService.getPlatformAnalytics()));
    }

    @GetMapping("/settings")
    @Operation(summary = "Get system settings (ADMIN)")
    public ResponseEntity<ApiResponse<Map<String, String>>> getSettings() {
        return ResponseEntity.ok(ApiResponse.success(adminService.getSettings()));
    }

    @PutMapping("/settings/{key}")
    @Operation(summary = "Update system setting (ADMIN)")
    public ResponseEntity<ApiResponse<Map<String, String>>> updateSetting(
            @PathVariable String key, @Valid @RequestBody SystemSettingRequest request) {
        return ResponseEntity.ok(ApiResponse.success(adminService.updateSetting(key, request)));
    }
}
