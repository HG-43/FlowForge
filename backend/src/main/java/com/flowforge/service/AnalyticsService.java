package com.flowforge.service;

import com.flowforge.dto.response.AnalyticsResponse;
import com.flowforge.entity.User;
import com.flowforge.entity.enums.Role;
import com.flowforge.entity.enums.TaskPriority;
import com.flowforge.entity.enums.TaskStatus;
import com.flowforge.repository.ProjectRepository;
import com.flowforge.repository.TaskRepository;
import com.flowforge.repository.UserRepository;
import com.flowforge.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AnalyticsService {

    private final TaskRepository taskRepository;
    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;

    @Cacheable(value = "analytics", key = "#currentUser.id + '-' + #currentUser.role")
    @Transactional(readOnly = true)
    public AnalyticsResponse getDashboardAnalytics(UserPrincipal currentUser) {
        Long userId = currentUser.getId();
        Role role = currentUser.getRole();
        LocalDate today = LocalDate.now();

        long totalProjects;
        long totalTasks;
        long completedTasks;
        long pendingTasks;
        long overdueTasks;

        if (role == Role.EMPLOYEE) {
            totalProjects = projectRepository.countAccessibleByUser(userId);
            totalTasks = taskRepository.countByAssigneeId(userId);
            completedTasks = taskRepository.countByAssigneeIdAndStatus(userId, TaskStatus.DONE);
            pendingTasks = totalTasks - completedTasks;
            overdueTasks = taskRepository.countOverdueByAssignee(userId, today, TaskStatus.DONE);
        } else if (role == Role.ADMIN) {
            totalProjects = projectRepository.count();
            totalTasks = taskRepository.count();
            completedTasks = taskRepository.countByStatus(TaskStatus.DONE);
            pendingTasks = totalTasks - completedTasks;
            overdueTasks = taskRepository.findByDueDateBeforeAndStatusNot(today, TaskStatus.DONE).size();
        } else {
            totalProjects = projectRepository.countAccessibleByUser(userId);
            totalTasks = taskRepository.countTasksInAccessibleProjects(userId);
            completedTasks = taskRepository.countByStatus(TaskStatus.DONE);
            pendingTasks = taskRepository.countPendingInAccessibleProjects(userId);
            overdueTasks = taskRepository.findByDueDateBeforeAndStatusNot(today, TaskStatus.DONE).size();
        }

        Map<String, Long> tasksByStatus = new LinkedHashMap<>();
        for (TaskStatus status : TaskStatus.values()) {
            if (role == Role.EMPLOYEE) {
                tasksByStatus.put(status.name(), taskRepository.countByAssigneeIdAndStatus(userId, status));
            } else {
                tasksByStatus.put(status.name(), taskRepository.countByStatus(status));
            }
        }

        Map<String, Long> tasksByPriority = new LinkedHashMap<>();
        for (TaskPriority priority : TaskPriority.values()) {
            tasksByPriority.put(priority.name(), 0L);
        }

        List<AnalyticsResponse.WeeklyPerformance> weekly = buildWeeklyPerformance();
        List<AnalyticsResponse.UserWorkload> workloads =
                role == Role.EMPLOYEE ? Collections.emptyList() : buildUserWorkloads();

        return AnalyticsResponse.builder()
                .totalProjects(totalProjects)
                .totalTasks(totalTasks)
                .completedTasks(completedTasks)
                .pendingTasks(pendingTasks)
                .overdueTasks(overdueTasks)
                .tasksByStatus(tasksByStatus)
                .tasksByPriority(tasksByPriority)
                .weeklyPerformance(weekly)
                .userWorkloads(workloads)
                .build();
    }

    @Cacheable(value = "analytics-team", key = "#currentUser.id")
    @Transactional(readOnly = true)
    public AnalyticsResponse getTeamAnalytics(UserPrincipal currentUser) {
        if (currentUser.getRole() == Role.EMPLOYEE) {
            return getDashboardAnalytics(currentUser);
        }
        return getDashboardAnalytics(currentUser);
    }

    @Transactional(readOnly = true)
    public AnalyticsResponse getPlatformAnalytics() {
        LocalDate today = LocalDate.now();
        long totalTasks = taskRepository.count();
        long completedTasks = taskRepository.countByStatus(TaskStatus.DONE);
        Map<String, Long> tasksByStatus = new LinkedHashMap<>();
        for (TaskStatus status : TaskStatus.values()) {
            tasksByStatus.put(status.name(), taskRepository.countByStatus(status));
        }
        Map<String, Long> tasksByPriority = new LinkedHashMap<>();
        for (TaskPriority priority : TaskPriority.values()) {
            tasksByPriority.put(priority.name(), 0L);
        }
        return AnalyticsResponse.builder()
                .totalProjects(projectRepository.count())
                .totalTasks(totalTasks)
                .completedTasks(completedTasks)
                .pendingTasks(totalTasks - completedTasks)
                .overdueTasks(taskRepository.findByDueDateBeforeAndStatusNot(today, TaskStatus.DONE).size())
                .tasksByStatus(tasksByStatus)
                .tasksByPriority(tasksByPriority)
                .weeklyPerformance(buildWeeklyPerformance())
                .userWorkloads(buildUserWorkloads())
                .build();
    }

    private List<AnalyticsResponse.WeeklyPerformance> buildWeeklyPerformance() {
        List<AnalyticsResponse.WeeklyPerformance> result = new ArrayList<>();
        Instant now = Instant.now();
        for (int i = 3; i >= 0; i--) {
            Instant weekStart = now.minus((i + 1) * 7L, ChronoUnit.DAYS);
            long completed = taskRepository.countCompletedSince(weekStart);
            result.add(AnalyticsResponse.WeeklyPerformance.builder()
                    .week("Week " + (4 - i))
                    .completed(completed)
                    .created(0)
                    .build());
        }
        return result;
    }

    private List<AnalyticsResponse.UserWorkload> buildUserWorkloads() {
        List<AnalyticsResponse.UserWorkload> workloads = new ArrayList<>();
        for (User user : userRepository.findByActiveTrue()) {
            long assigned = taskRepository.countByAssigneeId(user.getId());
            long completed = taskRepository.countByAssigneeIdAndStatus(user.getId(), TaskStatus.DONE);
            workloads.add(AnalyticsResponse.UserWorkload.builder()
                    .userId(user.getId())
                    .userName(user.getFullName())
                    .assignedTasks(assigned)
                    .completedTasks(completed)
                    .pendingTasks(assigned - completed)
                    .build());
        }
        return workloads;
    }
}
