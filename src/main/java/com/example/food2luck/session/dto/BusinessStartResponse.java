package com.example.food2luck.session.dto;

public class BusinessStartResponse {

    public Long sessionId;
    public Notification notification;

    public BusinessStartResponse(Long sessionId, Notification notification) {
        this.sessionId = sessionId;
        this.notification = notification;
    }

    public static class Notification {
        public String type;
        public String message;

        public Notification(String type, String message) {
            this.type = type;
            this.message = message;
        }
    }
}
