package com.mapmyfit.quiz_backend.quizapp.repository;

import com.mapmyfit.quiz_backend.quizapp.entity.Question;
import java.util.List;

public interface CustomQuestionRepo {
    List<String> findRandomQuestionsByCategory(String category, int numQ);
}
