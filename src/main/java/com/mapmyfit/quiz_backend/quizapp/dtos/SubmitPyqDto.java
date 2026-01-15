package com.mapmyfit.quiz_backend.quizapp.dtos;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SubmitPyqDto {
    @NotNull(message = "Pyq ID is required")
    String pyqId;
    @NotNull(message = "Selected answers are required")
    List<SelectedAnswer> selectedAnswers;
}
