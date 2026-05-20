package com.example.demo.exceptions;

public class ExamMustBeActiveException extends RuntimeException {
    public ExamMustBeActiveException(String message) {
        super(message);
    }
}
