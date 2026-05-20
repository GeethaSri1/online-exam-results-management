package com.example.demo.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Login Response DTO
 * Returns JWT token and user information after successful authentication
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class LoginResponseDTO {
    private String token;       // JWT token
    private String userId;      // rollNumber or teacherId
    private String email;
    private String role;        // STUDENT or TEACHER
    private String name;        // Student/Teacher name
}
