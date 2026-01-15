package com.mapmyfit.quiz_backend.quizapp.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserScoreResponseDto {
    private double totalQuiz;
    private double totalScore;
}
