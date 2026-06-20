package com.flowforge.service;

import com.flowforge.dto.response.AuditLogResponse;
import com.flowforge.dto.response.PageResponse;
import com.flowforge.entity.AuditLog;
import com.flowforge.entity.User;
import com.flowforge.repository.AuditLogRepository;
import com.flowforge.repository.UserRepository;
import com.flowforge.util.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuditService {

    private final AuditLogRepository auditLogRepository;
    private final UserRepository userRepository;

    @Transactional
    public void log(String action, String details, String targetType, Long targetId) {
        User actor = userRepository.findById(SecurityUtils.getCurrentUserId()).orElse(null);
        auditLogRepository.save(AuditLog.builder()
                .actor(actor)
                .action(action)
                .details(details)
                .targetType(targetType)
                .targetId(targetId)
                .build());
    }

    @Transactional(readOnly = true)
    public PageResponse<AuditLogResponse> getLogs(Pageable pageable) {
        return PageResponse.from(auditLogRepository.findAllByOrderByCreatedAtDesc(pageable)
                .map(AuditLogResponse::from));
    }
}
