package com.flowforge.dto.request;

import com.flowforge.entity.enums.TaskPriority;
import com.flowforge.entity.enums.TaskStatus;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDate;

@Data
public class TaskRequest {

    @NotBlank
    @Size(max = 300)
    private String title;

    @Size(max = 5000)
    private String description;

    private TaskStatus status;

    private TaskPriority priority;

    private LocalDate dueDate;

    @Min(0)
    @Max(100)
    private Integer progress;

    private Long assigneeId;

    @NotNull
    private Long projectId;
}
