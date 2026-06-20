package com.flowforge.repository;

import com.flowforge.entity.Task;
import com.flowforge.entity.enums.TaskPriority;
import com.flowforge.entity.enums.TaskStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {

    Page<Task> findByProjectId(Long projectId, Pageable pageable);

    @Query("SELECT t FROM Task t WHERE t.project.id = :projectId " +
           "AND (:status IS NULL OR t.status = :status) " +
           "AND (:priority IS NULL OR t.priority = :priority) " +
           "AND (:assigneeId IS NULL OR t.assignee.id = :assigneeId)")
    Page<Task> findByFilters(@Param("projectId") Long projectId,
                             @Param("status") TaskStatus status,
                             @Param("priority") TaskPriority priority,
                             @Param("assigneeId") Long assigneeId,
                             Pageable pageable);

    @Query("SELECT t FROM Task t WHERE t.assignee.id = :userId")
    Page<Task> findByAssigneeId(@Param("userId") Long userId, Pageable pageable);

    long countByStatus(TaskStatus status);

    long countByAssigneeIdAndStatus(Long assigneeId, TaskStatus status);

    @Query("SELECT COUNT(t) FROM Task t WHERE t.assignee.id = :userId")
    long countByAssigneeId(@Param("userId") Long userId);

    @Query("SELECT COUNT(t) FROM Task t WHERE t.status = 'DONE' AND t.updatedAt >= :since")
    long countCompletedSince(@Param("since") java.time.Instant since);

    List<Task> findByDueDateBeforeAndStatusNot(LocalDate date, TaskStatus status);

    @Query("SELECT t FROM Task t JOIN t.project p LEFT JOIN p.members m " +
           "WHERE t.status = 'DONE' AND t.updatedAt >= :since " +
           "AND (p.createdBy.id = :managerId OR m.user.id = :managerId)")
    List<Task> findRecentlyCompletedForManager(@Param("managerId") Long managerId, @Param("since") java.time.Instant since);

    @Query("SELECT COUNT(t) FROM Task t WHERE t.project.id IN " +
           "(SELECT DISTINCT p.id FROM Project p LEFT JOIN p.members m WHERE p.createdBy.id = :userId OR m.user.id = :userId)")
    long countTasksInAccessibleProjects(@Param("userId") Long userId);

    @Query("SELECT COUNT(t) FROM Task t WHERE t.status != 'DONE' AND t.project.id IN " +
           "(SELECT DISTINCT p.id FROM Project p LEFT JOIN p.members m WHERE p.createdBy.id = :userId OR m.user.id = :userId)")
    long countPendingInAccessibleProjects(@Param("userId") Long userId);

    @Query("SELECT COUNT(t) FROM Task t WHERE t.assignee.id = :userId AND t.dueDate < :today AND t.status <> :status")
    long countOverdueByAssignee(@Param("userId") Long userId, @Param("today") LocalDate today, @Param("status") TaskStatus status);
}
