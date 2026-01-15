package com.mapmyfit.quiz_backend.user.service;

import com.mapmyfit.quiz_backend.user.dtos.*;
import com.mapmyfit.quiz_backend.payload.GenericResponse;

public interface UserService {
    GenericResponse<?> registerUser(RegisterUserDto registerUserDto);

    GenericResponse<?> loginUser(LoginUserDto loginUserDto);

    GenericResponse<?> getUserByEmail(String email);

    GenericResponse<?> changePassword(ChangePasswordDto changePasswordDTO);

    GenericResponse<?> verifyOTPForPasswordReset(VerifyOTPForPasswordResetDto verifyOTPForPasswordResetDto);

    GenericResponse<?> verifyEmail(VerifyEmailDto verifyEmailDto);

}
