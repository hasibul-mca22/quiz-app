package com.mapmyfit.quiz_backend.email.service;

public interface EmailService {
    void sendEmail(String to, String subject, String text);

    void sendOTP(String to, String otp);
}
