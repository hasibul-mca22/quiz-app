package com.mapmyfit.quiz_backend.quizapp.repository;

import com.mapmyfit.quiz_backend.quizapp.entity.Score;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface ScoreRepository extends MongoRepository<Score, String> {
}
