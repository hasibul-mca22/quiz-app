package com.mapmyfit.quiz_backend.quizapp.dtos;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
public class CalculateResultResponse {
    private int right;
    private List<CalculateResultQuestion> questions = new ArrayList<>();
}
