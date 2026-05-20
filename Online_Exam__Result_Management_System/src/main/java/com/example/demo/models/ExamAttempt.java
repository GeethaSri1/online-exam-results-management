/*
 * © 2025 TOGARU SIVA CHAKRAM / PHENOM PEOPLE.
 * This code is proprietary and confidential.
 * Unauthorized copying of this file, via any medium, is strictly prohibited.
 */
package com.example.demo.models;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.List;

/**
 * Represents an attempt of an exam by a student.
 * Stores score details, submission status and result (Pass/Fail).
 *
 * Each record refers to one student's attempt for one exam.
 *
 * Author: Chakram
 * Version: 1.0
 * Since: 2025
 */
@Document(collection = "ExamAttempts")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ExamAttempt {

    /**
     * Unique identifier for the ExamAttempt in the database.
     */
    @Id
    private String id;

    /** Student must not be null */
    @NotNull(message = "Student details must be provided")
    private Student student;

    /** Exam must not be null */
    @NotNull(message = "Exam must be provided")
    private Exam exam;

    /** Score (cannot be negative) */
    @NotNull(message = "Score cannot be null")
    @Min(value = 0, message = "Score must be zero or greater")
    private Integer score;

    /** Whether student passed or not */
    @NotNull(message = "Pass/Fail status must be specified")
    private Boolean passed ;

    /** Submission status */
    @NotNull(message = "Submission status must be specified")
    private Boolean submitted;

    private List<String> answers;
}
