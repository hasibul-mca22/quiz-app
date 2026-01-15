package com.mapmyfit.quiz_backend.user.repository;

import com.mapmyfit.quiz_backend.user.entity.UserCredentials;
import org.bson.types.ObjectId;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserCredentialsRepository extends MongoRepository<UserCredentials, String> {
    UserCredentials findByUserId(String userId);
}
