package com.example.demo.exceptions;

public class StudentMustBeActiveException extends RuntimeException
{
    public StudentMustBeActiveException(String message) {
        super(message);
    }
}
