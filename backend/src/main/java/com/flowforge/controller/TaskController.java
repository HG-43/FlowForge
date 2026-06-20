package com.flowforge.controller;

import com.flowforge.dto.request.TaskRequest;
import com.flowforge.dto.request.TaskStatusUpdateRequest;
import com.flowforge.dto.response.ApiResponse;
import com.flowforge.dto.response.PageResponse;
import com.flowforge.dto.response.TaskResponse;
import com.flowforge.entity.enums.TaskPriority;
import com.flowforge.entity.enums.TaskStatus;
import com.flowforge.service.TaskService;
import com.flowforge.util.SecurityUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/tasks")
@RequiredArgsConstructor
@Tag(name = "Tasks")
@SecurityRequirement(name = "bearerAuth")
public class TaskController {

    private final TaskService taskService;

    @PostMapping
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    @Operation(summary = "Create a task (MANAGER/ADMIN)")
    public ResponseEntity<ApiResponse<TaskResponse>> create(@Valid @RequestBody TaskRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(taskService.create(request, SecurityUtils.getCurrentUser())));
    }

    @GetMapping("/project/{projectId}")
    @Operation(summary = "List tasks by project with filters")
    public ResponseEntity<ApiResponse<PageResponse<TaskResponse>>> listByProject(
            @PathVariable Long projectId,
            @RequestParam(required = false) TaskStatus status,
            @RequestParam(required = false) TaskPriority priority,
            @RequestParam(required = false) Long assigneeId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        var pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "updatedAt"));
        return ResponseEntity.ok(ApiResponse.success(
                taskService.getByProject(projectId, status, priority, assigneeId, pageable, SecurityUtils.getCurrentUser())));
    }

    @GetMapping("/my")
    @Operation(summary = "List tasks assigned to current user")
    public ResponseEntity<ApiResponse<PageResponse<TaskResponse>>> myTasks(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        var pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "dueDate"));
        return ResponseEntity.ok(ApiResponse.success(
                taskService.getMyTasks(pageable, SecurityUtils.getCurrentUser())));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get task by ID")
    public ResponseEntity<ApiResponse<TaskResponse>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(
                taskService.getById(id, SecurityUtils.getCurrentUser())));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    @Operation(summary = "Full task update (MANAGER/ADMIN)")
    public ResponseEntity<ApiResponse<TaskResponse>> update(
            @PathVariable Long id, @Valid @RequestBody TaskRequest request) {
        return ResponseEntity.ok(ApiResponse.success(
                taskService.update(id, request, SecurityUtils.getCurrentUser())));
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Update task status/progress (assignee or MANAGER/ADMIN)")
    public ResponseEntity<ApiResponse<TaskResponse>> updateStatus(
            @PathVariable Long id, @Valid @RequestBody TaskStatusUpdateRequest request) {
        return ResponseEntity.ok(ApiResponse.success(
                taskService.updateStatus(id, request, SecurityUtils.getCurrentUser())));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
    @Operation(summary = "Delete task (MANAGER/ADMIN)")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        taskService.delete(id, SecurityUtils.getCurrentUser());
        return ResponseEntity.ok(ApiResponse.success("Task deleted", null));
    }
}
