package com.platform.notificationservice.exception;

import java.time.Instant;
import java.util.List;

public class ApiError {
    private Instant timestamp = Instant.now();
    private int status;
    private String error;
    private List<String> messages;
    private String path;

    public ApiError(int status, String error, List<String> messages, String path) {
        this.status = status;
        this.error = error;
        this.messages = messages;
        this.path = path;
    }

    public Instant getTimestamp() { return timestamp; }
    public int getStatus() { return status; }
    public String getError() { return error; }
    public List<String> getMessages() { return messages; }
    public String getPath() { return path; }
}
