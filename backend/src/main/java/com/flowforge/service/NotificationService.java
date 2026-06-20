package com.flowforge.service;

import com.flowforge.dto.response.NotificationResponse;
import com.flowforge.dto.response.PageResponse;
import com.flowforge.entity.Notification;
import com.flowforge.entity.User;
import com.flowforge.entity.enums.NotificationType;
import com.flowforge.exception.ResourceNotFoundException;
import com.flowforge.repository.NotificationRepository;
import com.flowforge.websocket.NotificationPublisher;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final NotificationPublisher notificationPublisher;

    @Transactional
    public NotificationResponse create(User user, NotificationType type, String message, Long referenceId) {
        Notification notification = Notification.builder()
                .user(user)
                .type(type)
                .message(message)
                .referenceId(referenceId)
                .read(false)
                .build();
        notification = notificationRepository.save(notification);
        NotificationResponse response = NotificationResponse.from(notification);
        notificationPublisher.sendToUser(user.getEmail(), response);
        return response;
    }

    @Transactional(readOnly = true)
    public PageResponse<NotificationResponse> getUserNotifications(Long userId, Pageable pageable) {
        Page<NotificationResponse> page = notificationRepository
                .findByUserIdOrderByCreatedAtDesc(userId, pageable)
                .map(NotificationResponse::from);
        return PageResponse.from(page);
    }

    @Transactional(readOnly = true)
    public long getUnreadCount(Long userId) {
        return notificationRepository.countByUserIdAndReadFalse(userId);
    }

    @Transactional
    public void markAsRead(Long notificationId, Long userId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found"));
        if (!notification.getUser().getId().equals(userId)) {
            throw new ResourceNotFoundException("Notification not found");
        }
        notification.setRead(true);
        notificationRepository.save(notification);
    }

    @Transactional
    public void markAllAsRead(Long userId) {
        notificationRepository.markAllAsRead(userId);
    }
}
