package com.careerconnect.exception;

/** Maps to HTTP 404 in the REST layer (Day 3). */
public class NotFoundException extends RuntimeException {
    public NotFoundException(String message) { super(message); }
}
