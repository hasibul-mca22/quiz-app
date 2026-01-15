package com.mapmyfit.quiz_backend.subscription.service;

import com.mapmyfit.quiz_backend.payload.GenericResponse;
import com.mapmyfit.quiz_backend.subscription.dtos.CreateSubscriptionDto;
import org.springframework.stereotype.Service;

@Service
public interface SubscriptionService {
    GenericResponse<?> getAllSubscriptions();

    GenericResponse<?> saveSubscription(CreateSubscriptionDto createSubscriptionDto);
}
