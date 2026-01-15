package com.mapmyfit.quiz_backend.quizapp.dtos;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SubmitQuizDto {
    @NotNull(message = "Quiz ID is required")
    String quizId;
    @NotNull(message = "Selected answers are required")
    List<SelectedAnswer> selectedAnswers;
}

