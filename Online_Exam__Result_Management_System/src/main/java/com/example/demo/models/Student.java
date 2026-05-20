/*
 * © 2025 TOGARU SIVA CHAKRAM / PHENOM PEOPLE.
 * This code is proprietary and confidential.
 * Unauthorized copying of this file, via any medium, is strictly prohibited.
 */

package com.example.demo.models;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
/**
 * Represents a student registered for the Online Exam Management System.
 * Contains student personal and academic details used for authentication and exam allocation.
 *
 * @author Chakram
 * @version 1.0
 * @since 2025
 */
@Document(collection = "StudentRegistration")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Student {

    /**
     * Unique identifier for the student in the database.
     */
    @Id
    private String id;

    /**
     * Full name of the student.
     */
    @NotBlank(message = "Student name is required")
    private String studentName;

    /**
     * Unique roll number assigned to the student.
     * Example: 21MH1A0463
     */
    @NotBlank(message = "Roll number cannot be empty")
    private String rollNumber;

    /**
     * Email ID of the student used for communication and login.
     */
    @Email(message = "Please provide a valid email address")
    private String email;

    /**
     * Current academic year of the student.
     * Example: "3rd Year", "Final Year"
     */
    @NotBlank(message = "Year of study is required")
    private String yearOfStudy;

    /**
     * Status whether the student is active in the system.
     */
    private boolean isActive;

    /**
     * Indicates whether the entity is marked as deleted.
     * This flag is used for soft-delete operations. Instead of physically removing
     * the record from the database, it is marked as deleted and can be ignored in
     * queries or business logic.
     */
    private boolean isDeleted = false;
}

