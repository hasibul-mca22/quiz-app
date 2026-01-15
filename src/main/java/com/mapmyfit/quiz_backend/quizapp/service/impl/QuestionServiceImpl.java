package com.mapmyfit.quiz_backend.quizapp.service.impl;

import com.mapmyfit.quiz_backend.quizapp.dtos.CalculateResultQuestion;
import com.mapmyfit.quiz_backend.quizapp.dtos.CalculateResultResponse;
import com.mapmyfit.quiz_backend.quizapp.dtos.SelectedAnswer;
import com.mapmyfit.quiz_backend.quizapp.entity.Question;
import com.mapmyfit.quiz_backend.quizapp.repository.QuestionRepo;
import com.mapmyfit.quiz_backend.quizapp.service.QuestionService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Slf4j
public class QuestionServiceImpl implements QuestionService {
    private final QuestionRepo questionRepo;

    public QuestionServiceImpl(QuestionRepo questionRepo) {
        this.questionRepo = questionRepo;
    }

    public ResponseEntity<List<Question>> getAllQuestions() {
        try {
            return new ResponseEntity<>(questionRepo.findAll(), HttpStatus.OK);
        }catch (Exception e){
            e.printStackTrace();
        }
        return new ResponseEntity<>(new ArrayList<>(), HttpStatus.BAD_REQUEST);
    }

    public ResponseEntity<List<Question>> getQuestionsByCategory(String category) {
        try {
            return new ResponseEntity<>(questionRepo.findByCategory(category),HttpStatus.OK);
        }catch (Exception e){
            e.printStackTrace();
        }
        return new ResponseEntity<>(new ArrayList<>(), HttpStatus.BAD_REQUEST);

    }

    public ResponseEntity<String> addQuestion(Question question) {
        questionRepo.save(question);
        return new ResponseEntity<>("success",HttpStatus.CREATED);
    }

    @Override
    public CalculateResultResponse calculateResult(List<String> questionIds, List<SelectedAnswer> selectedAnswers) {
        try{
            List<Question> questions = questionRepo.findAllById(questionIds);
            Map<String, String> answerMap = selectedAnswers.stream()
                    .collect(Collectors.toMap(
                            SelectedAnswer::getQuestionId,
                            SelectedAnswer::getAnswer
                    ));
            int right = 0;
            CalculateResultResponse calculateResultResponse = new CalculateResultResponse();
            for(Question question : questions){
                String selectedAnswer = answerMap.get(question.getId());
                if(selectedAnswer != null && selectedAnswer.equals(question.getRightAnswer())) {
                    right++;
                }

                CalculateResultQuestion calculateResultQuestion = getCalculateResultQuestion(question, selectedAnswer);
                calculateResultResponse.getQuestions().add(calculateResultQuestion);
            }
            calculateResultResponse.setRight(right);
            return calculateResultResponse;
        } catch (Exception e) {
            log.error("Error calculating result: {}", e.getMessage(), e);
            throw new RuntimeException(e);
        }
    }

    private static CalculateResultQuestion getCalculateResultQuestion(Question question, String selectedAnswer) {
        CalculateResultQuestion calculateResultQuestion = new CalculateResultQuestion();
        calculateResultQuestion.setQuestionTitle(question.getQuestionTitle());
        calculateResultQuestion.setRightAnswer(question.getRightAnswer());
        calculateResultQuestion.setOption1(question.getOption1());
        calculateResultQuestion.setOption2(question.getOption2());
        calculateResultQuestion.setOption3(question.getOption3());
        calculateResultQuestion.setOption4(question.getOption4());
        calculateResultQuestion.setSelectedAnswer(selectedAnswer);
        return calculateResultQuestion;
    }
}