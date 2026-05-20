/*
 * © 2025 TOGARU SIVA CHAKRAM / PHENOM PEOPLE.
 * This code is proprietary and confidential.
 * Unauthorized copying of this file, via any medium, is strictly prohibited.
 */
package com.example.demo.models;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.DBRef;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * Represents a single exam question with options and correct answer.
 * Ensures validity and prevents incomplete data insertion into the database.
 *
 * @author Chakram
 * @version 1.1
 * @since 2025
 */
@Document(collection = "Questions")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Questions {

    /**
     * Unique identifier for the Questions in the database.
     */
    @Id
    private String id;

    /** Reference to the Exam to which this question belongs. */
    @DBRef
    private Exam exam;

    /** The text of the question */
    @NotBlank(message = "Question text cannot be empty")
    @Size(min = 10, max = 300, message = "Question text must contain between 10 and 300 characters")
    private String questionText;

    /** Option A */
    @NotBlank(message = "Option A cannot be blank")
    private String optionA;

    /** Option B */
    @NotBlank(message = "Option B cannot be blank")
    private String optionB;

    /** Option C */
    @NotBlank(message = "Option C cannot be blank")
    private String optionC;

    /** Option D */
    @NotBlank(message = "Option D cannot be blank")
    private String optionD;

    /**
     * Stores the correct MCQ option.
     * Must be only one of: A, B, C, D and case-insensitive.
     */
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    @NotBlank(message = "Correct answer must be provided")
    @Pattern(regexp = "^[ABCDabcd]$", message = "Correct answer must be one of A, B, C, or D")
    private String correctAnswer;

}
