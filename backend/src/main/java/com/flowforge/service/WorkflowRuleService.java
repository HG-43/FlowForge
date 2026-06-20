package com.flowforge.service;

import com.flowforge.dto.request.WorkflowRuleRequest;
import com.flowforge.dto.response.WorkflowRuleResponse;
import com.flowforge.entity.User;
import com.flowforge.entity.WorkflowRule;
import com.flowforge.exception.ResourceNotFoundException;
import com.flowforge.repository.UserRepository;
import com.flowforge.repository.WorkflowRuleRepository;
import com.flowforge.util.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class WorkflowRuleService {

    private final WorkflowRuleRepository workflowRuleRepository;
    private final UserRepository userRepository;
    private final AuditService auditService;

    @Transactional(readOnly = true)
    public List<WorkflowRuleResponse> listAll() {
        return workflowRuleRepository.findAll().stream().map(WorkflowRuleResponse::from).toList();
    }

    @Transactional
    public WorkflowRuleResponse create(WorkflowRuleRequest request) {
        User creator = userRepository.findById(SecurityUtils.getCurrentUserId()).orElseThrow();
        WorkflowRule rule = WorkflowRule.builder()
                .name(request.getName())
                .triggerType(request.getTriggerType())
                .actionType(request.getActionType())
                .description(request.getDescription())
                .enabled(request.getEnabled() == null || request.getEnabled())
                .createdBy(creator)
                .build();
        rule = workflowRuleRepository.save(rule);
        auditService.log("WORKFLOW_RULE_CREATED", "Created rule: " + rule.getName(), "WORKFLOW_RULE", rule.getId());
        return WorkflowRuleResponse.from(rule);
    }

    @Transactional
    public WorkflowRuleResponse update(Long id, WorkflowRuleRequest request) {
        WorkflowRule rule = findRule(id);
        rule.setName(request.getName());
        rule.setTriggerType(request.getTriggerType());
        rule.setActionType(request.getActionType());
        rule.setDescription(request.getDescription());
        if (request.getEnabled() != null) {
            rule.setEnabled(request.getEnabled());
        }
        rule = workflowRuleRepository.save(rule);
        return WorkflowRuleResponse.from(rule);
    }

    @Transactional
    public void delete(Long id) {
        WorkflowRule rule = findRule(id);
        workflowRuleRepository.delete(rule);
        auditService.log("WORKFLOW_RULE_DELETED", "Deleted rule: " + rule.getName(), "WORKFLOW_RULE", id);
    }

    private WorkflowRule findRule(Long id) {
        return workflowRuleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Workflow rule not found"));
    }
}
