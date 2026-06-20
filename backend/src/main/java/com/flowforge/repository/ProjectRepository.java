package com.flowforge.repository;

import com.flowforge.entity.Project;
import com.flowforge.entity.enums.ProjectStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {

    @Query("SELECT DISTINCT p FROM Project p LEFT JOIN p.members m WHERE p.createdBy.id = :userId OR m.user.id = :userId")
    Page<Project> findAccessibleByUser(@Param("userId") Long userId, Pageable pageable);

    @Query("SELECT DISTINCT p FROM Project p LEFT JOIN p.members m WHERE (p.createdBy.id = :userId OR m.user.id = :userId) AND p.status = :status")
    Page<Project> findAccessibleByUserAndStatus(@Param("userId") Long userId, @Param("status") ProjectStatus status, Pageable pageable);

    long countByStatus(ProjectStatus status);

    @Query("SELECT COUNT(DISTINCT p) FROM Project p LEFT JOIN p.members m WHERE p.createdBy.id = :userId OR m.user.id = :userId")
    long countAccessibleByUser(@Param("userId") Long userId);
}
