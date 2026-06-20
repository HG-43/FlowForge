package com.flowforge.controller;

import com.flowforge.dto.response.ApiResponse;
import com.flowforge.dto.response.AttachmentResponse;
import com.flowforge.service.AttachmentService;
import com.flowforge.util.SecurityUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/tasks/{taskId}/attachments")
@RequiredArgsConstructor
@Tag(name = "Attachments")
@SecurityRequirement(name = "bearerAuth")
public class AttachmentController {

    private final AttachmentService attachmentService;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Upload attachment to task")
    public ResponseEntity<ApiResponse<AttachmentResponse>> upload(
            @PathVariable Long taskId, @RequestPart("file") MultipartFile file) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(attachmentService.upload(taskId, file, SecurityUtils.getCurrentUser())));
    }

    @GetMapping
    @Operation(summary = "List task attachments")
    public ResponseEntity<ApiResponse<List<AttachmentResponse>>> list(@PathVariable Long taskId) {
        return ResponseEntity.ok(ApiResponse.success(attachmentService.getByTask(taskId)));
    }

    @DeleteMapping("/{attachmentId}")
    @Operation(summary = "Delete attachment")
    public ResponseEntity<ApiResponse<Void>> delete(
            @PathVariable Long taskId, @PathVariable Long attachmentId) {
        attachmentService.delete(attachmentId, SecurityUtils.getCurrentUser());
        return ResponseEntity.ok(ApiResponse.success("Attachment deleted", null));
    }
}
