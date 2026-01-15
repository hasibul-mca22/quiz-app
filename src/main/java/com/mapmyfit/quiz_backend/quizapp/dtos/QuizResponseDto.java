package com.mapmyfit.quiz_backend.quizapp.dtos;

import com.mapmyfit.quiz_backend.quizapp.entity.QuestionWrapper;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class QuizResponseDto {
    private String id;
    private String title;
    private String description;
    private String year;
    private String category;
    private double timeLimit;
    private boolean locked;
    private int length;
    private List<QuestionWrapper> quiz;
}
