package com.flowforge.dto.request;

import com.flowforge.entity.enums.TaskStatus;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class TaskStatusUpdateRequest {

    @NotNull
    private TaskStatus status;

    @Min(0)
    @Max(100)
    private Integer progress;
}
