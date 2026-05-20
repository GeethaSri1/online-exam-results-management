/*
 * © 2025 TOGARU SIVA CHAKRAM / PHENOM PEOPLE.
 *  This code is proprietary and confidential.
 * Unauthorized copying or distribution is strictly prohibited.
 */


package com.example.demo.dtos;

import lombok.Data;

/**
 * DTO for creating a Question
 */
@Data
public class QuestionRequestDTO {

    /** Question text */
    private String questionText;

    /** Option A */
    private String optionA;

    /** Option B */
    private String optionB;

    /** Option C */
    private String optionC;

    /** Option D */
    private String optionD;

    /** Correct answer */
    private String correctAnswer;
}