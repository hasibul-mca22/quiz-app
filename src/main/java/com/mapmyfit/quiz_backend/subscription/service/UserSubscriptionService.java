package com.mapmyfit.quiz_backend.subscription.service;

import com.mapmyfit.quiz_backend.payload.GenericResponse;

public interface UserSubscriptionService {
    GenericResponse<?> findUserSubscription(String userId);

    GenericResponse<?> createSubscription( String subscriptionId);

    GenericResponse<?> verifyPayment(String orderId, String subscriptionId);
}
