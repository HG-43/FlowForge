package com.flowforge.service;

import com.flowforge.dto.request.TaskRequest;
import com.flowforge.dto.request.TaskStatusUpdateRequest;
import com.flowforge.dto.response.PageResponse;
import com.flowforge.dto.response.TaskResponse;
import com.flowforge.entity.Project;
import com.flowforge.entity.Task;
import com.flowforge.entity.User;
import com.flowforge.entity.enums.NotificationType;
import com.flowforge.entity.enums.Role;
import com.flowforge.entity.enums.TaskPriority;
import com.flowforge.entity.enums.TaskStatus;
import com.flowforge.exception.ForbiddenException;
import com.flowforge.exception.ResourceNotFoundException;
import com.flowforge.repository.AttachmentRepository;
import com.flowforge.repository.CommentRepository;
import com.flowforge.repository.ProjectMemberRepository;
import com.flowforge.repository.ProjectRepository;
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
public class TaskService {

    private final TaskRepository taskRepository;
    private final ProjectRepository projectRepository;
    private final ProjectMemberRepository projectMemberRepository;
    private final UserRepository userRepository;
    private final CommentRepository commentRepository;
    private final AttachmentRepository attachmentRepository;
    private final NotificationService notificationService;

    @Transactional
    public TaskResponse create(TaskRequest request, UserPrincipal currentUser) {
        requireManagerOrAdmin(currentUser);
        Project project = projectRepository.findById(request.getProjectId())
                .orElseThrow(() -> new ResourceNotFoundException("Project not found"));
        verifyProjectAccess(project, currentUser);
        User creator = userRepository.findById(currentUser.getId()).orElseThrow();
        Task task = Task.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .status(request.getStatus() != null ? request.getStatus() : TaskStatus.TODO)
                .priority(request.getPriority() != null ? request.getPriority() : TaskPriority.MEDIUM)
                .dueDate(request.getDueDate())
                .progress(request.getProgress() != null ? request.getProgress() : 0)
                .project(project)
                .createdBy(creator)
                .build();
        if (request.getAssigneeId() != null) {
            User assignee = userRepository.findById(request.getAssigneeId())
                    .orElseThrow(() -> new ResourceNotFoundException("Assignee not found"));
            task.setAssignee(assignee);
        }
        task = taskRepository.save(task);
        if (task.getAssignee() != null) {
            notificationService.create(task.getAssignee(), NotificationType.TASK_ASSIGNED,
                    "You were assigned task: " + task.getTitle(), task.getId());
        }
        return toResponse(task);
    }

    @Transactional(readOnly = true)
    public PageResponse<TaskResponse> getByProject(Long projectId, TaskStatus status, TaskPriority priority,
                                                   Long assigneeId, Pageable pageable, UserPrincipal currentUser) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found"));
        verifyProjectAccess(project, currentUser);
        Page<Task> page = taskRepository.findByFilters(projectId, status, priority, assigneeId, pageable);
        return PageResponse.from(page.map(this::toResponse));
    }

    @Transactional(readOnly = true)
    public PageResponse<TaskResponse> getMyTasks(Pageable pageable, UserPrincipal currentUser) {
        Page<Task> page = taskRepository.findByAssigneeId(currentUser.getId(), pageable);
        return PageResponse.from(page.map(this::toResponse));
    }

    @Transactional(readOnly = true)
    public TaskResponse getById(Long id, UserPrincipal currentUser) {
        Task task = findTask(id);
        verifyProjectAccess(task.getProject(), currentUser);
        return toResponse(task);
    }

    @Transactional
    public TaskResponse update(Long id, TaskRequest request, UserPrincipal currentUser) {
        requireManagerOrAdmin(currentUser);
        Task task = findTask(id);
        verifyProjectAccess(task.getProject(), currentUser);
        TaskStatus previousStatus = task.getStatus();
        if (request.getTitle() != null) task.setTitle(request.getTitle());
        if (request.getDescription() != null) task.setDescription(request.getDescription());
        if (request.getStatus() != null) task.setStatus(request.getStatus());
        if (request.getPriority() != null) task.setPriority(request.getPriority());
        if (request.getDueDate() != null) task.setDueDate(request.getDueDate());
        if (request.getProgress() != null) task.setProgress(request.getProgress());
        if (request.getAssigneeId() != null) {
            User assignee = userRepository.findById(request.getAssigneeId())
                    .orElseThrow(() -> new ResourceNotFoundException("Assignee not found"));
            if (task.getAssignee() == null || !task.getAssignee().getId().equals(assignee.getId())) {
                task.setAssignee(assignee);
                notificationService.create(assignee, NotificationType.TASK_ASSIGNED,
                        "You were assigned task: " + task.getTitle(), task.getId());
            }
        }
        applyCompletionSideEffects(task, previousStatus);
        task = taskRepository.save(task);
        return toResponse(task);
    }

    @Transactional
    public TaskResponse updateStatus(Long id, TaskStatusUpdateRequest request, UserPrincipal currentUser) {
        Task task = findTask(id);
        verifyProjectAccess(task.getProject(), currentUser);
        if (currentUser.getRole() == Role.EMPLOYEE) {
            if (task.getAssignee() == null || !task.getAssignee().getId().equals(currentUser.getId())) {
                throw new ForbiddenException("You can only update tasks assigned to you");
            }
        }
        TaskStatus previousStatus = task.getStatus();
        task.setStatus(request.getStatus());
        if (request.getProgress() != null) {
            task.setProgress(request.getProgress());
        }
        applyCompletionSideEffects(task, previousStatus);
        task = taskRepository.save(task);
        return toResponse(task);
    }

    @Transactional
    public void delete(Long id, UserPrincipal currentUser) {
        requireManagerOrAdmin(currentUser);
        Task task = findTask(id);
        verifyProjectAccess(task.getProject(), currentUser);
        taskRepository.delete(task);
    }

    private void applyCompletionSideEffects(Task task, TaskStatus previousStatus) {
        if (task.getStatus() == TaskStatus.DONE && previousStatus != TaskStatus.DONE) {
            task.setProgress(100);
            notifyManagersOnCompletion(task);
            if (task.getAssignee() != null) {
                notificationService.create(task.getAssignee(), NotificationType.TASK_COMPLETED,
                        "Task completed: " + task.getTitle(), task.getId());
            }
        }
    }

    private void notifyManagersOnCompletion(Task task) {
        User projectOwner = task.getProject().getCreatedBy();
        if (projectOwner.getRole() == Role.MANAGER || projectOwner.getRole() == Role.ADMIN) {
            notificationService.create(projectOwner, NotificationType.TASK_COMPLETED,
                    "Task completed in " + task.getProject().getName() + ": " + task.getTitle(), task.getId());
        }
        userRepository.findByRole(Role.MANAGER).forEach(manager ->
                notificationService.create(manager, NotificationType.TASK_COMPLETED,
                        "Task completed: " + task.getTitle(), task.getId())
        );
    }

    private Task findTask(Long id) {
        return taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found"));
    }

    private void verifyProjectAccess(Project project, UserPrincipal user) {
        if (user.getRole() == Role.ADMIN) return;
        if (project.getCreatedBy().getId().equals(user.getId())) return;
        if (projectMemberRepository.existsByProjectIdAndUserId(project.getId(), user.getId())) return;
        throw new ForbiddenException("No access to this project");
    }

    private void requireManagerOrAdmin(UserPrincipal user) {
        if (user.getRole() != Role.ADMIN && user.getRole() != Role.MANAGER) {
            throw new ForbiddenException("Only MANAGER or ADMIN can perform this action");
        }
    }

    private TaskResponse toResponse(Task task) {
        long comments = commentRepository.findByTaskIdOrderByCreatedAtDesc(task.getId(), Pageable.unpaged()).getTotalElements();
        long attachments = attachmentRepository.findByTaskId(task.getId()).size();
        return TaskResponse.from(task, comments, attachments);
    }
}
