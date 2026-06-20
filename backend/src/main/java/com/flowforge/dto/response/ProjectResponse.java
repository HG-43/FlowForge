package com.flowforge.dto.response;

import com.flowforge.entity.Project;
import com.flowforge.entity.enums.ProjectStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProjectResponse {

    private Long id;
    private String name;
    private String description;
    private ProjectStatus status;
    private LocalDate deadline;
    private UserResponse createdBy;
    private List<UserResponse> members;
    private long taskCount;
    private Instant createdAt;
    private Instant updatedAt;

    public static ProjectResponse from(Project project, List<UserResponse> members, long taskCount) {
        return ProjectResponse.builder()
                .id(project.getId())
                .name(project.getName())
                .description(project.getDescription())
                .status(project.getStatus())
                .deadline(project.getDeadline())
                .createdBy(UserResponse.from(project.getCreatedBy()))
                .members(members)
                .taskCount(taskCount)
                .createdAt(project.getCreatedAt())
                .updatedAt(project.getUpdatedAt())
                .build();
    }
}
