package com.mapmyfit.quiz_backend.subscription.repository;

import com.mapmyfit.quiz_backend.subscription.entity.UserSubscription;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface UserSubscriptionRepository extends MongoRepository<UserSubscription, String> {
    UserSubscription findUserSubscriptionByUserId(String userId);
}
