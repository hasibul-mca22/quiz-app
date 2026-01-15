package com.mapmyfit.quiz_backend.quizapp.service;

import com.mapmyfit.quiz_backend.quizapp.dtos.CalculateResultResponse;
import com.mapmyfit.quiz_backend.quizapp.dtos.SelectedAnswer;
import com.mapmyfit.quiz_backend.quizapp.entity.Question;
import org.springframework.http.ResponseEntity;

import java.util.List;

public interface QuestionService {

    ResponseEntity<List<Question>> getAllQuestions();

    ResponseEntity<List<Question>> getQuestionsByCategory(String category);

    ResponseEntity<String> addQuestion(Question question);

    CalculateResultResponse calculateResult(List<String> questionIds, List<SelectedAnswer> selectedAnswers);
}
