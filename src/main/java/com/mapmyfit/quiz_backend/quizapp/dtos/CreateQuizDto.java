package com.mapmyfit.quiz_backend.quizapp.dtos;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateQuizDto {
    @NotNull(message = "Title is required")
    private String title;
    @NotNull(message = "Description is required")
    private String description;
    @NotNull(message = "Quiz category is required")
    private String quizCategory;
    @NotNull(message = "Time limit is required")
    private double timeLimit;
    @NotNull(message = "Number of questions and categories are required")
    private List<QuestionCategoryAndNo> categoriesAndNo;
}
