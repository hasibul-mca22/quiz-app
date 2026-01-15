package com.mapmyfit.quiz_backend.subscription.repository;

import com.mapmyfit.quiz_backend.subscription.entity.Subscription;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface SubscriptionRepository extends MongoRepository<Subscription, String> {
}
