package com.mapmyfit.quiz_backend.quizapp.controller;

import com.mapmyfit.quiz_backend.constants.HttpConstants;
import com.mapmyfit.quiz_backend.exception.HttpException;
import com.mapmyfit.quiz_backend.payload.GenericResponse;
import com.mapmyfit.quiz_backend.quizapp.dtos.CreatePyqDto;
import com.mapmyfit.quiz_backend.quizapp.dtos.CreateQuizDto;
import com.mapmyfit.quiz_backend.quizapp.dtos.SubmitPyqDto;
import com.mapmyfit.quiz_backend.quizapp.dtos.SubmitQuizDto;
import com.mapmyfit.quiz_backend.quizapp.service.PyqService;
import com.mapmyfit.quiz_backend.quizapp.service.ScoreService;
import com.mapmyfit.quiz_backend.quizapp.service.UserScoreService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("pyq")
public class PyqController {
    private final PyqService pyqService;
    private final UserScoreService userScoreService;
    private final ScoreService scoreService;

    public PyqController(PyqService pyqService, UserScoreService userScoreService, ScoreService scoreService) {
        this.pyqService = pyqService;
        this.userScoreService = userScoreService;
        this.scoreService = scoreService;
    }

    @GetMapping("/all")
    public ResponseEntity<?> getAllQuizzes(@RequestParam(required = false) String category, @RequestParam int pageNo) {
        try {
            GenericResponse<?> response = pyqService.getAllPyq(category, pageNo);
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
            GenericResponse<?> response = pyqService.getRecentPyq();
            if (response.getStatus().equals(HttpConstants.SUCCESS)) {
                return new ResponseEntity<>(response, HttpStatus.OK);
            }
            return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            throw new HttpException();
        }
    }

    @PostMapping("/create")
    public ResponseEntity<?> createQuiz(@Valid @RequestBody CreatePyqDto createPyqDto){
        try {
            GenericResponse<?> response = pyqService.createPyq(createPyqDto);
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
            GenericResponse<?> response = pyqService.getPyq(id);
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
            GenericResponse<?> response = pyqService.getPyqQuestions(id);
            if (response.getStatus().equals(HttpConstants.SUCCESS)) {
                return new ResponseEntity<>(response, HttpStatus.OK);
            }
            return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            throw new HttpException();
        }
    }

    @PostMapping("/submit")
    public ResponseEntity<?> submitQuiz(@Valid @RequestBody SubmitPyqDto submitPyqDto){
        try {
            GenericResponse<?> response = pyqService.calculateResult(submitPyqDto);
            if (response.getStatus().equals(HttpConstants.SUCCESS)) {
                return new ResponseEntity<>(response, HttpStatus.OK);
            }
            return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            throw new HttpException();
        }
    }

    @GetMapping("/score")
    public ResponseEntity<?> getPyqScore(@RequestParam String id){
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
