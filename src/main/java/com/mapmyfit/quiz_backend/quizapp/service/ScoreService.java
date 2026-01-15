package com.mapmyfit.quiz_backend.quizapp.service;

import com.mapmyfit.quiz_backend.payload.GenericResponse;

public interface ScoreService {
    GenericResponse<?> getScoreByScoreId(String scoreId);
}
