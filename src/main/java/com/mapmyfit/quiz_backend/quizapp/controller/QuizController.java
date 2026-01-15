package com.mapmyfit.quiz_backend.quizapp.controller;

import com.mapmyfit.quiz_backend.constants.HttpConstants;
import com.mapmyfit.quiz_backend.exception.HttpException;
import com.mapmyfit.quiz_backend.payload.GenericResponse;
import com.mapmyfit.quiz_backend.quizapp.dtos.CreateQuizDto;
import com.mapmyfit.quiz_backend.quizapp.dtos.SubmitQuizDto;
import com.mapmyfit.quiz_backend.quizapp.service.QuizService;
import com.mapmyfit.quiz_backend.quizapp.service.ScoreService;
import com.mapmyfit.quiz_backend.quizapp.service.UserScoreService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("quiz")
public class QuizController {
    private final QuizService quizService;
    private final UserScoreService userScoreService;
    private final ScoreService scoreService;

    public QuizController(QuizService quizService, UserScoreService userScoreService, ScoreService scoreService) {
        this.quizService = quizService;
        this.userScoreService = userScoreService;
        this.scoreService = scoreService;
    }

    @GetMapping("/all")
    public ResponseEntity<?> getAllQuizzes(@RequestParam (required = false) String category, @RequestParam int pageNo) {
        try {
            GenericResponse<?> response = quizService.getAllQuizzes(category, pageNo);
            if (response.getStatus().equals(HttpConstants.SUCCESS)) {
                return new ResponseEntity<>(response, HttpStatus.OK);
            }
            return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            throw new HttpException();
        }
    }

    @GetMapping("/categories")
    public ResponseEntity<?> getCategories(){
        try {
            GenericResponse<?> response = quizService.getCategories();
            if (response.getStatus().equals(HttpConstants.SUCCESS)) {
                return new ResponseEntity<>(response, HttpStatus.OK);
            }
            return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            throw new HttpException();
        }
    }

    @GetMapping("/recent")
    public ResponseEntity<?> getRecentQuizzes() {
        try {
            GenericResponse<?> response = quizService.getRecentQuiz();
            if (response.getStatus().equals(HttpConstants.SUCCESS)) {
                return new ResponseEntity<>(response, HttpStatus.OK);
            }
            return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            throw new HttpException();
        }
    }

    @PostMapping("/create")
    public ResponseEntity<?> createQuiz(@Valid @RequestBody CreateQuizDto createQuizDto){
        try {
            GenericResponse<?> response = quizService.createQuiz(createQuizDto);
            if (response.getStatus().equals(HttpConstants.SUCCESS)) {
                return new ResponseEntity<>(response, HttpStatus.OK);
            }
            return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            throw new HttpException();
        }
    }

    @GetMapping()
    public ResponseEntity<?> getQuiz(@RequestParam String id){
        try {
            GenericResponse<?> response = quizService.getQuiz(id);
            if (response.getStatus().equals(HttpConstants.SUCCESS)) {
                return new ResponseEntity<>(response, HttpStatus.OK);
            }
            return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            throw new HttpException();
        }
    }

    @GetMapping("/questions")
    public ResponseEntity<?> getQuizQuestions(@RequestParam String id){
        try {
            GenericResponse<?> response = quizService.getQuizQuestions(id);
            if (response.getStatus().equals(HttpConstants.SUCCESS)) {
                return new ResponseEntity<>(response, HttpStatus.OK);
            }
            return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            throw new HttpException();
        }
    }

    @PostMapping("/submit")
    public ResponseEntity<?> submitQuiz(@Valid @RequestBody SubmitQuizDto submitQuizDto){
        try {
            GenericResponse<?> response = quizService.calculateResult(submitQuizDto);
            if (response.getStatus().equals(HttpConstants.SUCCESS)) {
                return new ResponseEntity<>(response, HttpStatus.OK);
            }
            return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            throw new HttpException();
        }
    }

    @GetMapping("/dashboard")
    public ResponseEntity<?> getQuizDashboard(){
        try {
            GenericResponse<?> response = userScoreService.getUserScore();
            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            throw new HttpException();
        }
    }

    @GetMapping("/score")
    public ResponseEntity<?> getQuizScore(@RequestParam String id){
        try {
            GenericResponse<?> response = scoreService.getScoreByScoreId(id);
            if (response.getStatus().equals(HttpConstants.SUCCESS)) {
                return new ResponseEntity<>(response, HttpStatus.OK);
            }
            return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            throw new HttpException();
        }
    }
}