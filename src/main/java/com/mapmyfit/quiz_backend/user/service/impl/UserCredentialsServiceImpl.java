package com.mapmyfit.quiz_backend.user.service.impl;

import com.mapmyfit.quiz_backend.constants.HttpConstants;
import com.mapmyfit.quiz_backend.payload.GenericResponse;
import com.mapmyfit.quiz_backend.user.entity.UserCredentials;
import com.mapmyfit.quiz_backend.user.repository.UserCredentialsRepository;
import com.mapmyfit.quiz_backend.user.service.UserCredentialsService;
import lombok.extern.slf4j.Slf4j;
import org.bson.types.ObjectId;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class UserCredentialsServiceImpl implements UserCredentialsService {
    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder(12);

    private final UserCredentialsRepository userCredentialsRepository;

    public UserCredentialsServiceImpl(UserCredentialsRepository userCredentialsRepository) {
        this.userCredentialsRepository = userCredentialsRepository;
    }


    @Override
    public void registerUserCredentials(String userId, String password) {
        try {
            password = passwordEncoder.encode(password);
            final UserCredentials userCredentials = new UserCredentials();
            userCredentials.setUserId(userId);
            userCredentials.setPassword(password);
            userCredentialsRepository.save(userCredentials);
        } catch (Exception e) {
            log.error("Error registering user credentials: {}", e.getMessage(), e);
            throw new RuntimeException(e);
        }
    }

    @Override
    public UserCredentials findByUserId(String userId) {
        try {
            return userCredentialsRepository.findByUserId(userId);
        } catch (Exception e) {
            log.error("Error finding user credentials: {}", e.getMessage(), e);
            throw new RuntimeException(e);
        }
    }

    @Override
    public GenericResponse<?> changePassword(String userId, String newPassword) {
        try {
            UserCredentials userCredentials = findByUserId(userId);
            for (String oldPassword : userCredentials.getOldPasswords()) {
                if (passwordEncoder.matches(newPassword, oldPassword)) {
                    return new GenericResponse<>(HttpConstants.FAILURE,
                            "New password cannot be the same as any of your previous 3 passwords",
                            null);
                }
            }

            userCredentials.getOldPasswords().add(userCredentials.getPassword());
            userCredentials.setPassword(passwordEncoder.encode(newPassword));
            if (userCredentials.getOldPasswords().size() > 3) {
                userCredentials.getOldPasswords().remove(0);
            }
            userCredentialsRepository.save(userCredentials);
            return new GenericResponse<>(HttpConstants.SUCCESS, "Password changed successfully", null);
        } catch (Exception e) {
            log.error("Error changing password: {}", e.getMessage(), e);
            return new GenericResponse<>(
                    HttpConstants.FAILURE,
                    e.getMessage(),
                    null
            );
        }
    }

    @Override
    public GenericResponse<?> changePasswordWithCurrentPassword(String userId, String currentPassword, String newPassword) {
        try {
            UserCredentials userCredentials = findByUserId(userId);
            if (!passwordEncoder.matches(currentPassword, userCredentials.getPassword())) {
                return new GenericResponse<>(HttpConstants.FAILURE, "Old password is incorrect", null);
            }

            if (currentPassword.equals(newPassword)) {
                return new GenericResponse<>(HttpConstants.FAILURE, "New password cannot be the same as your old password", null);
            }

            return changePassword(userId, newPassword);
        } catch (Exception e) {
            log.error("Error changing password with current password: {}", e.getMessage(), e);
            return new GenericResponse<>(
                    HttpConstants.FAILURE,
                    e.getMessage(),
                    null
            );
        }
    }
}
