/*
 * © 2025 TOGARU SIVA CHAKRAM / PHENOM PEOPLE.
 *  This code is proprietary and confidential.
 * Unauthorized copying or distribution is strictly prohibited.
 */

package com.example.demo.dtos;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * DTO for student registration
 */
@Data
public class StudentRequestDTO {

    /** Student roll number */
    @NotBlank(message = "Roll number is required")
    private String rollNumber;

    /** Student full name */
    @NotBlank(message = "Student name is required")
    private String studentName;

    /** Year of study */
    private String yearOfStudy;

    /** Student email address */
    private String email;
}
