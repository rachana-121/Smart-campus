package com.campus.smartcampus.exception;

import org.springframework.http.HttpStatus;

public abstract class CampusException extends RuntimeException {
    private final HttpStatus status;

    public CampusException(String message, HttpStatus status) {
        super(message);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
