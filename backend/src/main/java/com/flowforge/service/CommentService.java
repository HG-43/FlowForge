package com.flowforge.service;

import com.flowforge.dto.request.CommentRequest;
import com.flowforge.dto.response.CommentResponse;
import com.flowforge.dto.response.PageResponse;
import com.flowforge.entity.Comment;
import com.flowforge.entity.Task;
import com.flowforge.entity.User;
import com.flowforge.entity.enums.NotificationType;
import com.flowforge.exception.ResourceNotFoundException;
import com.flowforge.repository.CommentRepository;
import com.flowforge.repository.TaskRepository;
import com.flowforge.repository.UserRepository;
import com.flowforge.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CommentService {

    private final CommentRepository commentRepository;
    private final TaskRepository taskRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    @Transactional
    public CommentResponse add(Long taskId, CommentRequest request, UserPrincipal currentUser) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found"));
        User author = userRepository.findById(currentUser.getId()).orElseThrow();
        Comment comment = Comment.builder()
                .content(request.getContent())
                .task(task)
                .author(author)
                .build();
        comment = commentRepository.save(comment);
        if (task.getAssignee() != null && !task.getAssignee().getId().equals(currentUser.getId())) {
            notificationService.create(task.getAssignee(), NotificationType.TASK_COMMENT,
                    "New comment on task: " + task.getTitle(), task.getId());
        }
        if (task.getCreatedBy() != null && !task.getCreatedBy().getId().equals(currentUser.getId())) {
            notificationService.create(task.getCreatedBy(), NotificationType.TASK_COMMENT,
                    "New comment on task: " + task.getTitle(), task.getId());
        }
        return CommentResponse.from(comment);
    }

    @Transactional(readOnly = true)
    public PageResponse<CommentResponse> getByTask(Long taskId, Pageable pageable) {
        Page<CommentResponse> page = commentRepository
                .findByTaskIdOrderByCreatedAtDesc(taskId, pageable)
                .map(CommentResponse::from);
        return PageResponse.from(page);
    }
}
