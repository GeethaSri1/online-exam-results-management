package com.example.demo.exceptions;

public class NoLateRegistrationException extends RuntimeException {
    public NoLateRegistrationException(String message) {
        super(message);
    }
}
