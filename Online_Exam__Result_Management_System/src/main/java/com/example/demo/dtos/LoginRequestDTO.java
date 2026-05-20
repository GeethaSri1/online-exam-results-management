package com.example.demo.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Login Request DTO
 * Used for both student and teacher login endpoints
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class LoginRequestDTO {
    private String userId;      // rollNumber for student, teacherId for teacher
    private String password;
}
