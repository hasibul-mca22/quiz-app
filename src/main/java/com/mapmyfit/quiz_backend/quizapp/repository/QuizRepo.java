package com.mapmyfit.quiz_backend.quizapp.repository;

import com.mapmyfit.quiz_backend.quizapp.entity.Quiz;
import com.mapmyfit.quiz_backend.quizapp.enums.CategoryEnum;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface QuizRepo extends MongoRepository<Quiz,String> {
    Page<Quiz> findByCategory(CategoryEnum category, Pageable pageable);
}