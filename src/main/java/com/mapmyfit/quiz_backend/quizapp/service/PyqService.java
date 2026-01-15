package com.mapmyfit.quiz_backend.quizapp.service;

import com.mapmyfit.quiz_backend.payload.GenericResponse;
import com.mapmyfit.quiz_backend.quizapp.dtos.CreatePyqDto;
import com.mapmyfit.quiz_backend.quizapp.dtos.SubmitPyqDto;

public interface PyqService {
    GenericResponse<?> createPyq(CreatePyqDto createPyqDto);

    GenericResponse<?> getPyqQuestions(String id);

    GenericResponse<?> getPyq(String id);

    GenericResponse<?> calculateResult(SubmitPyqDto submitPyqDto);

    GenericResponse<?> getAllPyq(String category, int pageNo);


    GenericResponse<?> getRecentPyq();
}
