package com.mapmyfit.quiz_backend.otp.repository;

import com.mapmyfit.quiz_backend.otp.entity.OTP;
import org.bson.types.ObjectId;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface OTPRepository extends MongoRepository<OTP, String> {
    OTP findByUserId(String id);
}
