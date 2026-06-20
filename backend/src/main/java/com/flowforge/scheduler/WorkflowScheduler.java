package com.flowforge.scheduler;

import com.flowforge.entity.Task;
import com.flowforge.entity.User;
import com.flowforge.entity.enums.NotificationType;
import com.flowforge.entity.enums.Role;
import com.flowforge.entity.enums.TaskStatus;
import com.flowforge.repository.TaskRepository;
import com.flowforge.repository.UserRepository;
import com.flowforge.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class WorkflowScheduler {

    private final TaskRepository taskRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    @Scheduled(cron = "0 0 8 * * *")
    @Transactional
    public void sendDeadlineReminders() {
        log.info("Running deadline reminder job");
        LocalDate tomorrow = LocalDate.now().plusDays(1);
        List<Task> dueSoon = taskRepository.findByDueDateBeforeAndStatusNot(tomorrow.plusDays(1), TaskStatus.DONE);
        for (Task task : dueSoon) {
            if (task.getDueDate() != null && task.getDueDate().equals(tomorrow) && task.getAssignee() != null) {
                notificationService.create(task.getAssignee(), NotificationType.DEADLINE_REMINDER,
                        "Reminder: Task '" + task.getTitle() + "' is due tomorrow", task.getId());
            }
        }
    }

    @Scheduled(cron = "0 0 9 * * *")
    @Transactional
    public void sendOverdueAlerts() {
        log.info("Running overdue task alert job");
        List<Task> overdue = taskRepository.findByDueDateBeforeAndStatusNot(LocalDate.now(), TaskStatus.DONE);
        for (Task task : overdue) {
            if (task.getAssignee() != null) {
                notificationService.create(task.getAssignee(), NotificationType.TASK_OVERDUE,
                        "Overdue: Task '" + task.getTitle() + "' was due " + task.getDueDate(), task.getId());
            }
            User owner = task.getProject().getCreatedBy();
            if (owner.getRole() == Role.MANAGER || owner.getRole() == Role.ADMIN) {
                notificationService.create(owner, NotificationType.TASK_OVERDUE,
                        "Overdue task in project " + task.getProject().getName() + ": " + task.getTitle(), task.getId());
            }
        }
    }

    @Scheduled(cron = "0 0 18 * * MON")
    @Transactional
    public void sendWeeklyPerformanceReport() {
        log.info("Running weekly performance report job");
        List<User> managers = userRepository.findByRole(Role.MANAGER);
        managers.addAll(userRepository.findByRole(Role.ADMIN));
        for (User manager : managers) {
            notificationService.create(manager, NotificationType.STATUS_CHANGE,
                    "Weekly performance report is ready. Check the analytics dashboard.", null);
        }
    }
}
