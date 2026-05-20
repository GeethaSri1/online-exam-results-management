package com.example.demo.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class QuestionReviewDTO {

    @NotBlank(message = "Question text must not be blank")
    @Size(min = 5, max = 500, message = "Question text must be between 5 and 500 characters")
    private String questionText;

    @NotBlank(message = "Option A must not be blank")
    @Size(max = 255, message = "Option A must not exceed 255 characters")
    private String optionA;

    @NotBlank(message = "Option B must not be blank")
    @Size(max = 255, message = "Option B must not exceed 255 characters")
    private String optionB;

    @NotBlank(message = "Option C must not be blank")
    @Size(max = 255, message = "Option C must not exceed 255 characters")
    private String optionC;

    @NotBlank(message = "Option D must not be blank")
    @Size(max = 255, message = "Option D must not exceed 255 characters")
    private String optionD;

    @NotBlank(message = "Correct answer must not be blank")
    @Pattern(regexp = "[ABCD]", message = "Correct answer must be one of A, B, C, or D")
    private String correctAnswer;

    @Pattern(regexp = "[ABCD]", message = "Selected answer must be one of A, B, C, or D")
    private String selectedAnswer;
}

