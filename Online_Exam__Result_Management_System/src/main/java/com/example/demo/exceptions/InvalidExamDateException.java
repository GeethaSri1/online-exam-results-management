package com.example.demo.exceptions;

public class InvalidExamDateException extends RuntimeException {
    public InvalidExamDateException(String message) {
        super(message);
    }
}
