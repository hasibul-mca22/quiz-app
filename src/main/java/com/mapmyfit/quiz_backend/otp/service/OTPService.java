package com.mapmyfit.quiz_backend.otp.service;

import com.mapmyfit.quiz_backend.payload.GenericResponse;

public interface OTPService {
    GenericResponse<?> sendOTP(String email);

    GenericResponse<?> verifyOTP(String email, String otp);
}

