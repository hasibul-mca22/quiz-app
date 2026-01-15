package com.mapmyfit.quiz_backend.quizapp.entity;

import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@Document(collection = "userScore")
public class UserScore {
    @Id
    private String id;
    @Indexed(unique = true)
    private String userId;
    private double totalScore;
    private double obtainedScore;
    List<String> quizScoreId = new ArrayList<>();
    List<String> pyqScoreId = new ArrayList<>();
}
