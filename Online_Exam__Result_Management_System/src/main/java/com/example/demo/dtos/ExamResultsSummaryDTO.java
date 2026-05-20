/*
 * © 2025 TOGARU SIVA CHAKRAM / PHENOM PEOPLE.
 * This code is proprietary and confidential.
 * Unauthorized copying of this file, via any medium, is strictly prohibited.
 */
package com.example.demo.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for displaying a single student's result in an exam results list.
 * Contains student info, score, pass/fail status, and accuracy percentage.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ExamResultsSummaryDTO {

    /** Student's full name */
    private String studentName;

    /** Student's roll number */
    private String rollNumber;

    /** Total score obtained */
    private Integer score;

    /** Total number of questions in the exam */
    private Integer totalQuestions;

    /** Percentage accuracy (score / totalQuestions * 100) */
    private Double accuracy;

    /** Whether the student passed the exam */
    private Boolean passed;

    /** Whether the exam was submitted */
    private Boolean submitted;
}
