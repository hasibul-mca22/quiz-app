package com.mapmyfit.quiz_backend.email.service.impl;

import com.mapmyfit.quiz_backend.email.constants.EmailConstants;
import com.mapmyfit.quiz_backend.email.service.EmailService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;


@Service
@Slf4j
public class EmailServiceImpl implements EmailService {

    private final JavaMailSender javaMailSender;

    public EmailServiceImpl(JavaMailSender javaMailSender) {
        this.javaMailSender = javaMailSender;
    }


    @Override
    public void sendEmail(String to, String subject, String text) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(to);
            message.setSubject(subject);
            message.setText(text);
            javaMailSender.send(message);
        } catch (Exception e) {
            log.error("Error sending email", e);
        }
    }

    @Override
    public void sendOTP(String to, String otp) {
        try {
            String message = EmailConstants.OTP_MAIL_BODY.replace("[OTP]", otp)
                    .replace("[EXPIRY_MINUTES]", "5");
            sendEmail(to, EmailConstants.OTP_MAIL_SUBJECT, message);
        } catch (Exception e) {
            log.error("Error sending email", e);
        }
    }
}
