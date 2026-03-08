package com.golive.backend.service;

import com.golive.backend.domain.notification.Notification;
import com.golive.backend.domain.notification.NotificationType;
import com.golive.backend.domain.user.User;
import com.golive.backend.dto.response.MessageResponse;
import com.golive.backend.dto.response.NotificationResponse;
import com.golive.backend.repository.NotificationRepository;
import com.golive.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.messaging.simp.SimpMessageSendingOperations;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;
    private final SimpMessageSendingOperations messagingTemplate;

    @Transactional
    public void createNotification(Long userId, NotificationType type, String title, String message, String link) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Notification notification = Notification.builder()
                .user(user)
                .type(type)
                .title(title)
                .message(message)
                .link(link)
                .build();

        notification = notificationRepository.save(notification);

        // Broadcast notification via WebSocket
        NotificationResponse response = NotificationResponse.fromNotification(notification);
        messagingTemplate.convertAndSend("/queue/user/" + userId + "/notifications", response);
    }

    @Transactional(readOnly = true)
    public Page<NotificationResponse> getNotifications(String username, Pageable pageable) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return notificationRepository.findByUserId(user.getId(), pageable)
                .map(NotificationResponse::fromNotification);
    }

    @Transactional(readOnly = true)
    public Page<NotificationResponse> getUnreadNotifications(String username, Pageable pageable) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return notificationRepository.findByUserIdAndIsReadFalse(user.getId(), pageable)
                .map(NotificationResponse::fromNotification);
    }

    @Transactional(readOnly = true)
    public long getUnreadCount(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return notificationRepository.countByUserIdAndIsReadFalse(user.getId());
    }

    @Transactional
    public MessageResponse markAsRead(String username, Long notificationId) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new RuntimeException("Notification not found"));

        if (!notification.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("This notification doesn't belong to you");
        }

        notification.markAsRead();
        notificationRepository.save(notification);

        return MessageResponse.of("Notification marked as read");
    }

    @Transactional
    public MessageResponse markAllAsRead(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Page<Notification> unreadNotifications = notificationRepository.findByUserIdAndIsReadFalse(
                user.getId(),
                Pageable.unpaged()
        );

        unreadNotifications.forEach(Notification::markAsRead);
        notificationRepository.saveAll(unreadNotifications);

        return MessageResponse.of("All notifications marked as read");
    }
}