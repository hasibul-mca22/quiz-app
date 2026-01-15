package com.mapmyfit.quiz_backend.quizapp.dtos;

import com.mapmyfit.quiz_backend.quizapp.entity.Score;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
public class ScoreResponseDto {
    private String id;
    private String quizId;
    private double obtainedScore;
    private double totalScore;
    private double right;
    private List<CalculateResultQuestion> questions;

    public ScoreResponseDto(Score score) {
        this.id = score.getId();
        this.quizId = score.getQuizId();
        this.obtainedScore = score.getObtainedScore();
        this.totalScore = score.getTotalScore();
        this.right = score.getObtainedScore();
        this.questions = score.getSubmittedQuestions() != null ? score.getSubmittedQuestions() : List.of();
    }
}
