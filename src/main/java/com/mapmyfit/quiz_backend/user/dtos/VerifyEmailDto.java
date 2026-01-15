package com.mapmyfit.quiz_backend.user.dtos;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class VerifyEmailDto {
    @NotNull(message = "Email is required")
    private String email;
    @NotNull(message = "OTP is required")
    private String otp;
}
