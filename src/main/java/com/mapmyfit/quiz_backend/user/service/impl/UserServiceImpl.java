package com.mapmyfit.quiz_backend.user.service.impl;

import com.mapmyfit.quiz_backend.constants.HttpConstants;
import com.mapmyfit.quiz_backend.otp.service.OTPService;
import com.mapmyfit.quiz_backend.payload.GenericResponse;
import com.mapmyfit.quiz_backend.user.dtos.*;
import com.mapmyfit.quiz_backend.user.entity.User;
import com.mapmyfit.quiz_backend.user.repository.UserRepository;
import com.mapmyfit.quiz_backend.user.service.UserCredentialsService;
import com.mapmyfit.quiz_backend.user.service.UserService;
import com.mapmyfit.quiz_backend.utils.JwtUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;
    private final UserCredentialsService userCredentialsService;
    private final AuthenticationManager authenticationManager;
    private final OTPService otpService;
    @Autowired
    private JwtUtil jwtUtil;

    public UserServiceImpl(UserRepository userRepository, UserCredentialsService userCredentialsService, AuthenticationManager authenticationManager, OTPService otpService) {
        this.userRepository = userRepository;
        this.userCredentialsService = userCredentialsService;
        this.authenticationManager = authenticationManager;
        this.otpService = otpService;
    }

    @Override
    public GenericResponse<?> registerUser(RegisterUserDto registerUserDto) {
        try {
            User existingUser = userRepository.findByEmail(registerUserDto.getEmail());
            if (existingUser != null) {
                return new GenericResponse<>(HttpConstants.FAILURE, "User with this email already exists", null);
            }

            User user = new User(registerUserDto.getName(), registerUserDto.getEmail());
            user = userRepository.save(user);
            userCredentialsService.registerUserCredentials(user.getId(), registerUserDto.getPassword());
            return otpService.sendOTP(registerUserDto.getEmail());
        } catch (Exception e) {
            log.error("Error registering user: {}", e.getMessage(), e);
            return new GenericResponse<>(HttpConstants.FAILURE, "Error during registration: " + e.getMessage(), null);
        }
    }

    @Override
    public GenericResponse<?> loginUser(LoginUserDto loginUserDto) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(loginUserDto.getEmail(), loginUserDto.getPassword())
            );

            if (authentication.isAuthenticated()) {
                User user = userRepository.findByEmail(loginUserDto.getEmail());
                if (user == null) {
                    return new GenericResponse<>(HttpConstants.FAILURE, "User not found", null);
                }

                if(!user.isVerified()){
                    return new GenericResponse<>(HttpConstants.FAILURE, "Email not verified, Please verify your email", null);
                }

                String token = jwtUtil.generateToken(user);
                LoginResponseDto responseDto = new LoginResponseDto();
                responseDto.setToken(token);
                responseDto.setEmail(user.getEmail());
                responseDto.setName(user.getName());
                return new GenericResponse<>(HttpConstants.SUCCESS, "Login successful", responseDto);
            } else {
                return new GenericResponse<>(HttpConstants.FAILURE, "Invalid credentials", null);
            }
        } catch (BadCredentialsException e) {
            log.warn("Bad credentials for user {}", loginUserDto.getEmail());
            return new GenericResponse<>(HttpConstants.FAILURE, "Invalid email or password", null);
        } catch (Exception e) {
            log.error("Error during login: {}", e.getMessage(), e);
            return new GenericResponse<>(HttpConstants.FAILURE, "Authentication failed: " + e.getMessage(), null);
        }
    }

    @Override
    public GenericResponse<?> getUserByEmail(String email) {
        try {
            User user = userRepository.findByEmail(email);

            if (user == null) {
                return new GenericResponse<>(
                        HttpConstants.FAILURE,
                        "User not found",
                        null
                );
            }
            UserResponseDto userResponseDto = new UserResponseDto(user);
            return new GenericResponse<>(
                    HttpConstants.SUCCESS,
                    "User retrieved successfully",
                    userResponseDto
            );
        } catch (Exception e) {
            return new GenericResponse<>(
                    HttpConstants.FAILURE,
                    e.getMessage(),
                    null
            );
        }
    }

    @Override
    public GenericResponse<?> changePassword(ChangePasswordDto changePasswordDTO) {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String email = authentication.getName();
            User user = userRepository.findByEmail(email);
            if (user == null) {
                return new GenericResponse<>(HttpConstants.FAILURE, "User not found", null);
            }
            return userCredentialsService.changePasswordWithCurrentPassword(user.getId(), changePasswordDTO.getCurrentPassword(), changePasswordDTO.getNewPassword());
        } catch (Exception e) {
            return new GenericResponse<>(HttpConstants.FAILURE, "Error changing password: " + e.getMessage(), null);
        }
    }

    @Override
    public GenericResponse<?> verifyOTPForPasswordReset(VerifyOTPForPasswordResetDto verifyOTPForPasswordResetDto) {
        try {
            GenericResponse<?> otpResponse = otpService.verifyOTP(verifyOTPForPasswordResetDto.getEmail(), verifyOTPForPasswordResetDto.getOtp());
            if (otpResponse.getStatus().equals(HttpConstants.FAILURE)) {
                return otpResponse;
            }
            User user = userRepository.findByEmail(verifyOTPForPasswordResetDto.getEmail());
            return userCredentialsService.changePassword(user.getId(), verifyOTPForPasswordResetDto.getPassword());
        } catch (Exception e) {
            return new GenericResponse<>(HttpConstants.FAILURE, "Error verifying OTP: " + e.getMessage(), null);
        }
    }

    @Override
    public GenericResponse<?> verifyEmail(VerifyEmailDto verifyEmailDto) {
        try {
            GenericResponse<?> response = otpService.verifyOTP(verifyEmailDto.getEmail(), verifyEmailDto.getOtp());
            if(response.status.equals(HttpConstants.FAILURE)){
                return response;
            }

            User user = userRepository.findByEmail(verifyEmailDto.getEmail());
            if (user == null){
                return new GenericResponse<>(HttpConstants.FAILURE, "Error verifying OTP: ", null);
            }

            user.setVerified(true);
            userRepository.save(user);

            return new GenericResponse<>(HttpConstants.SUCCESS, "Email verified successfully", null);
        } catch (Exception e) {
            return new GenericResponse<>(HttpConstants.FAILURE, "Error verifying OTP: " + e.getMessage(), null);
        }
    }
}
