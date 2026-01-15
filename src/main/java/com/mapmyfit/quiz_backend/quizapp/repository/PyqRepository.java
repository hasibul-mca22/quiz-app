package com.mapmyfit.quiz_backend.quizapp.repository;

import com.mapmyfit.quiz_backend.quizapp.entity.Pyq;
import com.mapmyfit.quiz_backend.quizapp.enums.CategoryEnum;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PyqRepository extends MongoRepository<Pyq, String> {
    Page<Pyq> findByCategory(CategoryEnum category, Pageable pageable);
}
