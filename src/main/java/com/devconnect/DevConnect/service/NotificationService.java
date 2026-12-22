package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.ReviewDtos.NotificationResponse;
import com.devconnect.DevConnect.exception.ApiException;
import com.devconnect.DevConnect.model.Notification;
import com.devconnect.DevConnect.repository.NotificationRepository;
import com.devconnect.DevConnect.security.CurrentUser;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@Transactional
public class NotificationService {
    private final NotificationRepository notifications;
    private final CurrentUser currentUser;

    public NotificationService(NotificationRepository notifications, CurrentUser currentUser) {
        this.notifications = notifications;
        this.currentUser = currentUser;
    }

    @Transactional(readOnly = true)
    public List<NotificationResponse> mine() {
        return notifications.findByRecipientIdOrderByIdDesc(currentUser.get().getId()).stream()
                .map(NotificationResponse::of).toList();
    }

    public NotificationResponse markSeen(Long id) {
        Notification n = notifications.findById(id).orElseThrow(() -> ApiException.notFound("Notification"));
        if (!n.getRecipient().getId().equals(currentUser.get().getId())) throw ApiException.forbidden();
        n.markSeen();
        return NotificationResponse.of(n);
    }
}