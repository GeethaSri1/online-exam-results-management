package com.example.demo.dtos;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ResultDTO {
    @NotNull(message = "Score must not be null")
    @Min(value = 0, message = "Score must be zero or positive")
    private int score;

    @NotNull(message = "Total questions must not be null")
    @Min(value = 1, message = "Total questions must be at least 1")
    private int totalQuestions;
}
