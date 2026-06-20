package com.flowforge.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class WorkflowRuleRequest {

    @NotBlank
    @Size(max = 200)
    private String name;

    @NotBlank
    private String triggerType;

    @NotBlank
    private String actionType;

    @Size(max = 2000)
    private String description;

    private Boolean enabled;
}
