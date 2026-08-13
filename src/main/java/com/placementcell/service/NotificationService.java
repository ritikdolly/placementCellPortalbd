package com.placementcell.service;

import com.placementcell.entity.Notification;
import com.placementcell.entity.User;
import com.placementcell.entity.enums.Role;
import com.placementcell.repository.NotificationRepository;
import com.placementcell.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;

    public void notifyUser(Long userId, String title, String content, String link) {
        User user = userRepository.findById(userId).orElse(null);
        if (user == null) return;

        Notification notification = Notification.builder()
                .user(user)
                .title(title)
                .content(content)
                .link(link)
                .isRead(false)
                .build();
        notificationRepository.save(notification);
    }

    public void notifyAdmins(String title, String content, String link) {
        List<User> admins = userRepository.findByRole(Role.ROLE_PLACEMENT_ADMIN);
        admins.addAll(userRepository.findByRole(Role.ROLE_SUPER_ADMIN));

        for (User admin : admins) {
            notifyUser(admin.getId(), title, content, link);
        }
    }

    public Page<Notification> getUserNotifications(Long userId, Pageable pageable) {
        return notificationRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable);
    }

    public long getUnreadCount(Long userId) {
        return notificationRepository.countByUserIdAndIsReadFalse(userId);
    }

    public void markAsRead(Long notificationId) {
        notificationRepository.findById(notificationId).ifPresent(n -> {
            n.setRead(true);
            notificationRepository.save(n);
        });
    }

    public void markAllAsRead(Long userId) {
        List<Notification> unread = notificationRepository.findByUserIdAndIsReadFalse(userId);
        unread.forEach(n -> n.setRead(true));
        notificationRepository.saveAll(unread);
    }
}
