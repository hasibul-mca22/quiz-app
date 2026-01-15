package com.mapmyfit.quiz_backend.user.service;

import com.mapmyfit.quiz_backend.payload.GenericResponse;
import com.mapmyfit.quiz_backend.user.entity.UserCredentials;
import org.bson.types.ObjectId;

public interface UserCredentialsService {
    void registerUserCredentials(String userId, String password);

    UserCredentials findByUserId(String userId);

    GenericResponse<?> changePassword(String userId, String newPassword);

    GenericResponse<?> changePasswordWithCurrentPassword(String userId, String currentPassword, String newPassword);
}
