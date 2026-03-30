package com.example.notification_service.exception;

public class DuplicateResourceException extends RuntimeException {

    public DuplicateResourceException(String msg) {
        super(msg);
    }
}