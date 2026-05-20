/*
 * © 2025 TOGARU SIVA CHAKRAM / PHENOM PEOPLE.
 *  This code is proprietary and confidential.
 * Unauthorized copying or distribution is strictly prohibited.
 */

package com.example.demo.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalTime;


/**
 * DTO for creating an Exam
 */
@Data
public class ExamRequestDTO {

    /** Exam subject name */
    @NotBlank
    private String subjectName;

    /** Exam date */
    @NotNull
    private LocalDate dateOfExam;

    /** Exam duration - optional, defaults to 1 hour */
    private LocalTime examDuration;

    /** Total number of questions - optional, defaults to 10 */
    private Integer noOfQuestions;

    /** Cutoff marks - optional, defaults to 50% */
    private Integer cutoffMarks;

    /** Exam active status */
    @NotNull
    private Boolean isActive;

    /** ID of the teacher creating this exam - optional, can be extracted from JWT */
    private String createdByTeacherId;

    /** Name of the teacher creating this exam - optional, can be extracted from JWT */
    private String createdByTeacherName;
}