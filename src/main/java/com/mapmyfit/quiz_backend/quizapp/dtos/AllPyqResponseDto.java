package com.mapmyfit.quiz_backend.quizapp.dtos;

import com.mapmyfit.quiz_backend.quizapp.entity.Pyq;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
public class AllPyqResponseDto {
    private List<Pyq> pyqs;
    private int totalPages;
    private int currentPage;
    private long totalElements;
    private boolean hasNext;
    private boolean hasPrevious;
    private int pageSize;
}
