package com.mapmyfit.quiz_backend.quizapp.service;

import com.mapmyfit.quiz_backend.payload.GenericResponse;
import com.mapmyfit.quiz_backend.quizapp.dtos.CalculateResultQuestion;
import com.mapmyfit.quiz_backend.quizapp.entity.UserScore;

import java.util.List;

public interface UserScoreService {
    GenericResponse<?> getUserScore();

    GenericResponse<?> saveUserScoreQuiz(String userId, String quizId, double obtainedScore, double totalScore, List<CalculateResultQuestion> submittedQuestions);

    GenericResponse<?> saveUserScorePyq(String userId, String quizId, double obtainedScore, double totalScore, List<CalculateResultQuestion> submittedQuestions);

    UserScore getRecentScores();
}
