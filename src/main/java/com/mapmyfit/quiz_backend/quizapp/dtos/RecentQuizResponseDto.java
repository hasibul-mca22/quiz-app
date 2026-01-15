package com.mapmyfit.quiz_backend.quizapp.dtos;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class RecentQuizResponseDto {
    private String quizId;
    private String scoreId;
    private String title;
    private String description;
    private String category;
    private int totalQuestions;
    private double obtainedScore;
    private double totalScore;
}
