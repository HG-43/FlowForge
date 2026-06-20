package com.flowforge.service;

import com.flowforge.dto.request.ProjectRequest;
import com.flowforge.dto.response.PageResponse;
import com.flowforge.dto.response.ProjectResponse;
import com.flowforge.dto.response.UserResponse;
import com.flowforge.entity.Project;
import com.flowforge.entity.ProjectMember;
import com.flowforge.entity.User;
import com.flowforge.entity.enums.ProjectStatus;
import com.flowforge.exception.ForbiddenException;
import com.flowforge.exception.ResourceNotFoundException;
import com.flowforge.repository.ProjectMemberRepository;
import com.flowforge.repository.ProjectRepository;
import com.flowforge.repository.TaskRepository;
import com.flowforge.repository.UserRepository;
import com.flowforge.security.UserPrincipal;
import com.flowforge.entity.enums.Role;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final ProjectMemberRepository projectMemberRepository;
    private final UserRepository userRepository;
    private final TaskRepository taskRepository;

    @Transactional
    public ProjectResponse create(ProjectRequest request, UserPrincipal currentUser) {
        requireManagerOrAdmin(currentUser);
        User creator = userRepository.findById(currentUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Project project = Project.builder()
                .name(request.getName())
                .description(request.getDescription())
                .status(request.getStatus() != null ? request.getStatus() : ProjectStatus.PLANNING)
                .deadline(request.getDeadline())
                .createdBy(creator)
                .build();
        project = projectRepository.save(project);
        if (request.getMemberIds() != null) {
            for (Long memberId : request.getMemberIds()) {
                addMemberInternal(project, memberId);
            }
        }
        return toResponse(project);
    }

    @Transactional(readOnly = true)
    public PageResponse<ProjectResponse> getAccessible(UserPrincipal currentUser, ProjectStatus status, Pageable pageable) {
        Page<Project> page;
        if (currentUser.getRole() == Role.ADMIN) {
            page = projectRepository.findAll(pageable);
        } else if (status != null) {
            page = projectRepository.findAccessibleByUserAndStatus(currentUser.getId(), status, pageable);
        } else {
            page = projectRepository.findAccessibleByUser(currentUser.getId(), pageable);
        }
        return PageResponse.from(page.map(this::toResponse));
    }

    @Transactional(readOnly = true)
    public ProjectResponse getById(Long id, UserPrincipal currentUser) {
        Project project = findProject(id);
        verifyAccess(project, currentUser);
        return toResponse(project);
    }

    @Transactional
    public ProjectResponse update(Long id, ProjectRequest request, UserPrincipal currentUser) {
        Project project = findProject(id);
        verifyManageAccess(project, currentUser);
        if (request.getName() != null) project.setName(request.getName());
        if (request.getDescription() != null) project.setDescription(request.getDescription());
        if (request.getStatus() != null) project.setStatus(request.getStatus());
        if (request.getDeadline() != null) project.setDeadline(request.getDeadline());
        project = projectRepository.save(project);
        return toResponse(project);
    }

    @Transactional
    public ProjectResponse archive(Long id, UserPrincipal currentUser) {
        Project project = findProject(id);
        verifyManageAccess(project, currentUser);
        project.setStatus(ProjectStatus.ARCHIVED);
        return toResponse(projectRepository.save(project));
    }

    @Transactional
    public void delete(Long id, UserPrincipal currentUser) {
        Project project = findProject(id);
        verifyManageAccess(project, currentUser);
        if (currentUser.getRole() != Role.ADMIN) {
            throw new ForbiddenException("Only ADMIN can permanently delete projects");
        }
        projectRepository.delete(project);
    }

    @Transactional
    public ProjectResponse addMember(Long projectId, Long userId, UserPrincipal currentUser) {
        Project project = findProject(projectId);
        verifyManageAccess(project, currentUser);
        addMemberInternal(project, userId);
        return toResponse(project);
    }

    @Transactional
    public void removeMember(Long projectId, Long userId, UserPrincipal currentUser) {
        Project project = findProject(projectId);
        verifyManageAccess(project, currentUser);
        projectMemberRepository.deleteByProjectIdAndUserId(projectId, userId);
    }

    private void addMemberInternal(Project project, Long userId) {
        if (!projectMemberRepository.existsByProjectIdAndUserId(project.getId(), userId)) {
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));
            projectMemberRepository.save(ProjectMember.builder().project(project).user(user).build());
        }
    }

    private Project findProject(Long id) {
        return projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found"));
    }

    private void verifyAccess(Project project, UserPrincipal user) {
        if (user.getRole() == Role.ADMIN) return;
        if (project.getCreatedBy().getId().equals(user.getId())) return;
        if (projectMemberRepository.existsByProjectIdAndUserId(project.getId(), user.getId())) return;
        throw new ForbiddenException("No access to this project");
    }

    private void verifyManageAccess(Project project, UserPrincipal user) {
        requireManagerOrAdmin(user);
    }

    private void requireManagerOrAdmin(UserPrincipal user) {
        if (user.getRole() != Role.ADMIN && user.getRole() != Role.MANAGER) {
            throw new ForbiddenException("Only MANAGER or ADMIN can perform this action");
        }
    }

    private ProjectResponse toResponse(Project project) {
        List<UserResponse> members = projectMemberRepository.findByProjectId(project.getId()).stream()
                .map(pm -> UserResponse.from(pm.getUser()))
                .toList();
        long taskCount = taskRepository.findByProjectId(project.getId(), Pageable.unpaged()).getTotalElements();
        return ProjectResponse.from(project, members, taskCount);
    }
}
