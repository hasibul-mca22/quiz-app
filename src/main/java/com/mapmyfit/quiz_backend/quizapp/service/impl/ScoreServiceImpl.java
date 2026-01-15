package com.mapmyfit.quiz_backend.quizapp.service.impl;

import com.mapmyfit.quiz_backend.constants.HttpConstants;
import com.mapmyfit.quiz_backend.payload.GenericResponse;
import com.mapmyfit.quiz_backend.quizapp.dtos.ScoreResponseDto;
import com.mapmyfit.quiz_backend.quizapp.entity.Score;
import com.mapmyfit.quiz_backend.quizapp.repository.ScoreRepository;
import com.mapmyfit.quiz_backend.quizapp.service.ScoreService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@Slf4j
public class ScoreServiceImpl implements ScoreService {
    private final ScoreRepository scoreRepository;

    public ScoreServiceImpl(ScoreRepository scoreRepository) {
        this.scoreRepository = scoreRepository;
    }

    @Override
    public GenericResponse<?> getScoreByScoreId(String scoreId) {
        try {
            Optional<Score> score = scoreRepository.findById(scoreId);
            if (score.isPresent()) {
                return new GenericResponse<>(HttpConstants.SUCCESS, "Score retrieved successfully", new ScoreResponseDto(score.get()));
            } else {
                return new GenericResponse<>(HttpConstants.FAILURE, "Score not found", null);
            }
        } catch (Exception e) {
            log.error("Error retrieving score with ID {}: {}", scoreId, e.getMessage(), e);
            throw new RuntimeException(e);
        }
    }
}
