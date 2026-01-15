package com.mapmyfit.quiz_backend.quizapp.dtos;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class QuestionCategoryAndNo {
    @NotNull(message = "Category is required")
    private String category;
    @NotNull(message = "Number of questions is required")
    private int numOfQuestions;
}
