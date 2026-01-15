package com.mapmyfit.quiz_backend.quizapp.entity;

import com.mapmyfit.quiz_backend.quizapp.enums.CategoryEnum;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.DBRef;

import java.util.List;

@Data
@Document(collection = "quiz")
public class Quiz {
    @Id
    private String id;  
    private String title;
    private String description;
    private CategoryEnum category;
    private double timeLimit;
    private boolean locked = true;
    private List<String> questionsIds;
}
