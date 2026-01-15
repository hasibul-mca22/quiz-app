package com.mapmyfit.quiz_backend.quizapp.dtos;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreatePyqDto {
    @NotNull(message = "Category is required")
    private String category;
    @NotNull(message = "Number of questions is required")
    private int numOfQuestions;
    @NotNull(message = "Title is required")
    private String title;
    @NotNull(message = "Description is required")
    private String description;
    @NotNull(message = "Time limit is required")
    private double timeLimit;
    @NotNull(message = "Year is required")
    private String year;
}
