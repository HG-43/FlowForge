package com.flowforge.dto.response;

import com.flowforge.entity.WorkflowRule;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WorkflowRuleResponse {

    private Long id;
    private String name;
    private String triggerType;
    private String actionType;
    private String description;
    private boolean enabled;
    private Instant createdAt;

    public static WorkflowRuleResponse from(WorkflowRule rule) {
        return WorkflowRuleResponse.builder()
                .id(rule.getId())
                .name(rule.getName())
                .triggerType(rule.getTriggerType())
                .actionType(rule.getActionType())
                .description(rule.getDescription())
                .enabled(rule.isEnabled())
                .createdAt(rule.getCreatedAt())
                .build();
    }
}
