package com.mapmyfit.quiz_backend.quizapp.service;

import com.mapmyfit.quiz_backend.payload.GenericResponse;
import com.mapmyfit.quiz_backend.quizapp.dtos.CreateQuizDto;
import com.mapmyfit.quiz_backend.quizapp.dtos.SubmitQuizDto;
import com.mapmyfit.quiz_backend.quizapp.entity.QuestionWrapper;
import org.apache.catalina.connector.Response;
import org.springframework.http.ResponseEntity;

import java.util.List;

public interface QuizService {

    GenericResponse<?> createQuiz(CreateQuizDto createQuizDto);

    GenericResponse<?> getQuizQuestions(String id);

    GenericResponse<?> getQuiz(String id);

    GenericResponse<?> calculateResult(SubmitQuizDto submitQuizDto);

    GenericResponse<?> getAllQuizzes(String category, int pageNo);

    GenericResponse<?> getCategories();

    GenericResponse<?> getRecentQuiz();
}
