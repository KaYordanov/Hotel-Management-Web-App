package com.hotel.app.exceptions;

public class OpenAiReasoningException extends RuntimeException {
    public OpenAiReasoningException(String message) {
        super(message);
    }
}
