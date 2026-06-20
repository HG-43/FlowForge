package com.flowforge.dto.response;

import com.flowforge.entity.Attachment;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AttachmentResponse {

    private Long id;
    private String fileName;
    private String fileUrl;
    private String contentType;
    private long fileSize;
    private UserResponse uploadedBy;
    private Long taskId;
    private Instant createdAt;

    public static AttachmentResponse from(Attachment attachment) {
        return AttachmentResponse.builder()
                .id(attachment.getId())
                .fileName(attachment.getFileName())
                .fileUrl(attachment.getFileUrl())
                .contentType(attachment.getContentType())
                .fileSize(attachment.getFileSize())
                .uploadedBy(UserResponse.from(attachment.getUploadedBy()))
                .taskId(attachment.getTask().getId())
                .createdAt(attachment.getCreatedAt())
                .build();
    }
}
