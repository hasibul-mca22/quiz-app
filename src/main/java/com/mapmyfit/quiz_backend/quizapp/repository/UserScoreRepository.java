package com.mapmyfit.quiz_backend.quizapp.repository;

import com.mapmyfit.quiz_backend.quizapp.entity.UserScore;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface UserScoreRepository extends MongoRepository<UserScore, String> {
    UserScore findByUserId(String userId);
}
