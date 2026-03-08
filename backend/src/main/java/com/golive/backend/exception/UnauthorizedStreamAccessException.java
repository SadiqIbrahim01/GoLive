package com.golive.backend.exception;

public class UnauthorizedStreamAccessException extends RuntimeException {
    public UnauthorizedStreamAccessException(String message) {
        super(message);
    }
}