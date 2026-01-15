package com.mapmyfit.quiz_backend.user.entity;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@Document(collection = "userCredentials")
public class UserCredentials {
    @Id
    private String id;
    private String userId;
    @NonNull
    private String password;
    @NonNull
    private List<String> oldPasswords = new ArrayList<>();
}
