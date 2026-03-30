package com.example.notification_service.exception;
import com.example.notification_service.exception.ResourceNotFoundException;

public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String msg) {
        super(msg);
    }
}