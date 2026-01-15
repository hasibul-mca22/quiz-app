package com.mapmyfit.quiz_backend.user.dtos;

import com.mapmyfit.quiz_backend.user.entity.User;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserResponseDto {
    User user;
}
