package com.mapmyfit.quiz_backend.otp.service.impl;

import com.mapmyfit.quiz_backend.constants.HttpConstants;
import com.mapmyfit.quiz_backend.email.service.EmailService;
import com.mapmyfit.quiz_backend.otp.entity.OTP;
import com.mapmyfit.quiz_backend.otp.repository.OTPRepository;
import com.mapmyfit.quiz_backend.otp.service.OTPService;
import com.mapmyfit.quiz_backend.payload.GenericResponse;
import com.mapmyfit.quiz_backend.user.entity.User;
import com.mapmyfit.quiz_backend.user.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Slf4j
@Service
public class OTPServiceImpl implements OTPService {
    private static final int OTP_EXPIRATION_TIME = 5;
    private final OTPRepository otpRepository;
    private final EmailService emailService;
    private final UserRepository userRepository;

    public OTPServiceImpl(OTPRepository otpRepository, EmailService emailService, UserRepository userRepository) {
        this.otpRepository = otpRepository;
        this.emailService = emailService;
        this.userRepository = userRepository;
    }


    @Override
    public GenericResponse<?> sendOTP(String email) {
        try {
            User user = userRepository.findByEmail(email);
            if (user == null) {
                return new GenericResponse<>(HttpConstants.FAILURE, "User not found", null);
            }
            OTP otp = otpRepository.findByUserId(user.getId());

            if (otp == null) {
                otp = new OTP();
                otp.setUserId(user.getId());
            }

            otp.setOtp(String.valueOf((int) (Math.random() * 90000) + 10000));
            otp.setUsed(false);
            otpRepository.save(otp);
            emailService.sendOTP(email, otp.getOtp());
            return new GenericResponse<>(HttpConstants.SUCCESS, "OTP sent successfully", null);
        } catch (Exception e) {
            log.error("Error sending OTP: {}", e.getMessage(), e);
            return new GenericResponse<>(HttpConstants.FAILURE, "Error sending OTP: ", null);
        }
    }

    @Override
    public GenericResponse<?> verifyOTP(String email, String otp) {
        try {
            User user = userRepository.findByEmail(email);
            if (user == null) {
                return new GenericResponse<>(HttpConstants.FAILURE, "User not found", null);
            }
            OTP otpFromDB = otpRepository.findByUserId(user.getId());

            if (otpFromDB != null) {
                if (otpFromDB.getOtp().equals(otp)) {
                    if (otpFromDB.getLastModifiedDate().plusMinutes(OTP_EXPIRATION_TIME).isBefore(LocalDateTime.now())) {
                        return new GenericResponse<>(HttpConstants.FAILURE, "OTP expired", null);
                    }
                    if (otpFromDB.isUsed()) {
                        return new GenericResponse<>(HttpConstants.FAILURE, "OTP already used", null);
                    }
                    otpFromDB.setUsed(true);
                    otpRepository.save(otpFromDB);
                    return new GenericResponse<>(HttpConstants.SUCCESS, "OTP verified successfully", null);
                }
            }

            return new GenericResponse<>(HttpConstants.FAILURE, "Invalid OTP! Please try again", null);

        } catch (Exception e) {
            log.error("Error verifying OTP: {}", e.getMessage(), e);
            return new GenericResponse<>(HttpConstants.FAILURE, "Error verifying OTP: " + e.getMessage(), null);
        }
    }
}
