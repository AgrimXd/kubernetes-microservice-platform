package com.platform.notificationservice.model;

import java.time.Instant;
import java.util.concurrent.atomic.AtomicLong;

public class Notification {

    private static final AtomicLong SEQUENCE = new AtomicLong();

    private final long id;
    private final Long userId;
    private final String message;
    private final Instant sentAt;
    private NotificationStatus status;

    public Notification(Long userId, String message) {
        this.id = SEQUENCE.incrementAndGet();
        this.userId = userId;
        this.message = message;
        this.sentAt = Instant.now();
        this.status = NotificationStatus.SENT;
    }

    public long getId() { return id; }
    public Long getUserId() { return userId; }
    public String getMessage() { return message; }
    public Instant getSentAt() { return sentAt; }
    public NotificationStatus getStatus() { return status; }
    public void setStatus(NotificationStatus status) { this.status = status; }
}
