package com.golive.backend.exception;

public class ActiveStreamExistsException extends RuntimeException {
    public ActiveStreamExistsException(String message) {
        super(message);
    }
}