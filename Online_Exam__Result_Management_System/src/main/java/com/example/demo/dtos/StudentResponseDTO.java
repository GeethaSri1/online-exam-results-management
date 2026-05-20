/*
 * © 2025 TOGARU SIVA CHAKRAM / PHENOM PEOPLE.
 *  This code is proprietary and confidential.
 * Unauthorized copying or distribution is strictly prohibited.
 */
package com.example.demo.dtos;

import lombok.Data;

/**
 * DTO for student response
 */
@Data
public class StudentResponseDTO {

    /** Student ID */
    private String id;

    /** Student roll number */
    private String rollNumber;

    /** Student name */
    private String studentName;

    /** Year of study */
    private String yearOfStudy;

    /** Student email */
    private String email;

    /** Student active status */
    private Boolean isActive;
}