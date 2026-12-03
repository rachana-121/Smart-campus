package com.campus.smartcampus.exception;

import org.springframework.http.HttpStatus;

public class ResourceUnavailableException extends CampusException {
    public ResourceUnavailableException(String message) {
        super(message, HttpStatus.GONE);
    }
}