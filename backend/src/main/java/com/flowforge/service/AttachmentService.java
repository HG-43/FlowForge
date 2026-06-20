package com.flowforge.service;

import com.flowforge.dto.response.AttachmentResponse;
import com.flowforge.entity.Attachment;
import com.flowforge.entity.Task;
import com.flowforge.entity.User;
import com.flowforge.exception.ResourceNotFoundException;
import com.flowforge.repository.AttachmentRepository;
import com.flowforge.repository.TaskRepository;
import com.flowforge.repository.UserRepository;
import com.flowforge.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AttachmentService {

    private final AttachmentRepository attachmentRepository;
    private final TaskRepository taskRepository;
    private final UserRepository userRepository;
    private final FileStorageService fileStorageService;

    @Transactional
    public AttachmentResponse upload(Long taskId, MultipartFile file, UserPrincipal currentUser) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found"));
        User uploader = userRepository.findById(currentUser.getId()).orElseThrow();
        String fileUrl = fileStorageService.store(file);
        Attachment attachment = Attachment.builder()
                .fileName(file.getOriginalFilename())
                .fileUrl(fileUrl)
                .contentType(file.getContentType())
                .fileSize(file.getSize())
                .task(task)
                .uploadedBy(uploader)
                .build();
        attachment = attachmentRepository.save(attachment);
        return AttachmentResponse.from(attachment);
    }

    @Transactional(readOnly = true)
    public List<AttachmentResponse> getByTask(Long taskId) {
        return attachmentRepository.findByTaskId(taskId).stream()
                .map(AttachmentResponse::from)
                .toList();
    }

    @Transactional
    public void delete(Long attachmentId, UserPrincipal currentUser) {
        Attachment attachment = attachmentRepository.findById(attachmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Attachment not found"));
        attachmentRepository.delete(attachment);
    }
}
