package com.mapmyfit.quiz_backend.quizapp.entity;

import com.mapmyfit.quiz_backend.quizapp.dtos.CalculateResultQuestion;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@Document(collection = "scores")
public class Score {
    @Id
    private String id;
    private String quizId;
    private double obtainedScore;
    private double totalScore;
    private List<CalculateResultQuestion> submittedQuestions;
}
