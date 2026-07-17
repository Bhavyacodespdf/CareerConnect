package com.careerconnect.exception;

/** Maps to HTTP 400: deadline passed, ineligible application, invalid field values. */
public class BusinessRuleException extends RuntimeException {
    private final String code;
    public BusinessRuleException(String code, String message) { super(message); this.code = code; }
    public String getCode() { return code; }
}
