/*
 * © 2025 TOGARU SIVA CHAKRAM / PHENOM PEOPLE.
 * This code is proprietary and confidential.
 * Unauthorized copying of this file, via any medium, is strictly prohibited.
 */

package com.example.demo.models;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Represents an exam entity in the Online Exam Results Management System.
 * Used for configuring and scheduling online exams.
 *
 * @author Chakram
 * @version 1.0
 * @since 2025
 */
@Document(collection = "Exam")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Exam {

    /**
     * Unique identifier for the Exam in the database.
     */
    @Id
    private String id;

    /** Name of the subject or exam title */
    @NotBlank(message = "Subject name cannot be empty")
    @Size(min = 2, max = 50, message = "Subject name must be between 3 and 50 characters")
    private String subjectName;

    /** Date when the exam is scheduled */
    @NotNull(message = "Date of exam must be provided")
    @FutureOrPresent(message = "Exam date must be today or future")
    private LocalDate dateOfExam;

    /** Duration of the exam */
    @NotNull(message = "Exam duration cannot be null")
    private LocalTime examDuration;

    /** Total number of questions */
    @NotNull(message = "Number of questions is required")
    @Min(value = 1, message = "There must be at least 1 question")
    @Max(value = 20, message = "Questions cannot exceed 20")
    private Integer noOfQuestions;

    /** Minimum marks to pass */
    @NotNull(message = "Cutoff marks are required")
    @Min(value = 1, message = "Cutoff must be at least 1")
    private Integer cutoffMarks;

    /** Availability/activation status */
    private Boolean isActive = true;

    /** ID of the teacher who created this exam */
    private String createdByTeacherId;

    /** Name of the teacher who created this exam */
    private String createdByTeacherName;

    /**
     * Indicates whether the entity is marked as deleted.
     * This flag is used for soft-delete operations. Instead of physically removing
     * the record from the database, it is marked as deleted and can be ignored in
     * queries or business logic.
     */
    private  Boolean isDeleted = false;

}
