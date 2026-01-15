package com.mapmyfit.quiz_backend.subscription.entity;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@Document(collection = "user_subscription")
public class UserSubscription {
    @Id
    private String id;
    @NonNull
    @Indexed(unique = true)
    private String userId;
    @NonNull
    private String subscriptionId;
    private String razorpayOrderId;
    private LocalDate startDate;
    private LocalDate endDate;
}
