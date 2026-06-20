package com.flowforge.controller;

import com.flowforge.dto.request.WorkflowRuleRequest;
import com.flowforge.dto.response.ApiResponse;
import com.flowforge.dto.response.WorkflowRuleResponse;
import com.flowforge.service.WorkflowRuleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/workflows")
@RequiredArgsConstructor
@Tag(name = "Workflows")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasAnyRole('MANAGER', 'ADMIN')")
public class WorkflowController {

    private final WorkflowRuleService workflowRuleService;

    @GetMapping("/rules")
    @Operation(summary = "List workflow automation rules")
    public ResponseEntity<ApiResponse<List<WorkflowRuleResponse>>> list() {
        return ResponseEntity.ok(ApiResponse.success(workflowRuleService.listAll()));
    }

    @PostMapping("/rules")
    @Operation(summary = "Create workflow rule")
    public ResponseEntity<ApiResponse<WorkflowRuleResponse>> create(@Valid @RequestBody WorkflowRuleRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(workflowRuleService.create(request)));
    }

    @PutMapping("/rules/{id}")
    @Operation(summary = "Update workflow rule")
    public ResponseEntity<ApiResponse<WorkflowRuleResponse>> update(
            @PathVariable Long id, @Valid @RequestBody WorkflowRuleRequest request) {
        return ResponseEntity.ok(ApiResponse.success(workflowRuleService.update(id, request)));
    }

    @DeleteMapping("/rules/{id}")
    @Operation(summary = "Delete workflow rule")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        workflowRuleService.delete(id);
        return ResponseEntity.ok(ApiResponse.success("Rule deleted", null));
    }
}
