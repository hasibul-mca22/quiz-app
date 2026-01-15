package com.mapmyfit.quiz_backend.quizapp.entity;

import com.mapmyfit.quiz_backend.quizapp.enums.CategoryEnum;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.List;

@Data
@NoArgsConstructor
@Document(collection = "pyq")
public class Pyq {
    @Id
    private String id;
    private String title;
    private String description;
    private String year;
    private CategoryEnum category;
    private double timeLimit;
    private boolean locked = true;
    private List<String> questionsIds;
}
