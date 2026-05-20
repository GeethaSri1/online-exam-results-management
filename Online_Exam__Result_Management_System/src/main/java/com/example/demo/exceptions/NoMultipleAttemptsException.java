package com.example.demo.exceptions;

public class NoMultipleAttemptsException extends RuntimeException {
    public NoMultipleAttemptsException(String message) {
        super(message);
    }
}
