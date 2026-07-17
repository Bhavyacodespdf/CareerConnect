package com.careerconnect.chat;

/**
 * Raised when the LLM runtime cannot serve a request (down, timeout, bad model).
 * Mapped to a controlled 503 by the REST layer (NFR-05, section 8.8).
 */
public class ChatUnavailableException extends RuntimeException {
    public ChatUnavailableException(String message, Throwable cause) { super(message, cause); }
    public ChatUnavailableException(String message) { super(message); }
}
