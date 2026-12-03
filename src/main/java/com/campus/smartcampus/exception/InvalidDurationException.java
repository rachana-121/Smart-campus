package com.campus.smartcampus.exception;

import org.springframework.http.HttpStatus;

public class InvalidDurationException extends CampusException {
    public InvalidDurationException(String message) {
        super(message, HttpStatus.BAD_REQUEST);
    }
}