package com.platform.notificationservice.service;

import com.platform.notificationservice.dto.NotificationRequest;
import com.platform.notificationservice.model.Notification;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);

    // In-memory store standing in for an email/SMS/push provider integration.
    private final Map<Long, Notification> store = new ConcurrentHashMap<>();

    public Notification send(NotificationRequest request) {
        Notification notification = new Notification(request.getUserId(), request.getMessage());
        store.put(notification.getId(), notification);
        log.info("Notification sent to userId={}: {}", request.getUserId(), request.getMessage());
        return notification;
    }

    public List<Notification> getAll() {
        return Collections.unmodifiableList(List.copyOf(store.values()));
    }
}
