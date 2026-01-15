package com.mapmyfit.quiz_backend.subscription.service.impl;

import com.mapmyfit.quiz_backend.constants.HttpConstants;
import com.mapmyfit.quiz_backend.payload.GenericResponse;
import com.mapmyfit.quiz_backend.subscription.dtos.AllSubscriptionResponseDto;
import com.mapmyfit.quiz_backend.subscription.dtos.CreateSubscriptionDto;
import com.mapmyfit.quiz_backend.subscription.dtos.SubscriptionResponse;
import com.mapmyfit.quiz_backend.subscription.entity.Subscription;
import com.mapmyfit.quiz_backend.subscription.entity.UserSubscription;
import com.mapmyfit.quiz_backend.subscription.repository.SubscriptionRepository;
import com.mapmyfit.quiz_backend.subscription.repository.UserSubscriptionRepository;
import com.mapmyfit.quiz_backend.subscription.service.SubscriptionService;
import com.mapmyfit.quiz_backend.user.entity.User;
import com.mapmyfit.quiz_backend.user.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@Slf4j
public class SubscriptionServiceImpl implements SubscriptionService {
    private final SubscriptionRepository subscriptionRepository;
    private final UserSubscriptionRepository userSubscriptionRepository;
    private final UserRepository userRepository;

    public SubscriptionServiceImpl(SubscriptionRepository subscriptionRepository, UserSubscriptionRepository userSubscriptionRepository, UserRepository userRepository) {
        this.subscriptionRepository = subscriptionRepository;
        this.userSubscriptionRepository = userSubscriptionRepository;
        this.userRepository = userRepository;
    }

    @Override
    public GenericResponse<?> getAllSubscriptions() {
        try {
            String email = SecurityContextHolder.getContext().getAuthentication().getName();
            User user = userRepository.findByEmail(email);
            List<Subscription> subscriptions = subscriptionRepository.findAll();
            if (subscriptions.isEmpty()) {
                return new GenericResponse<>(HttpConstants.FAILURE, "No subscriptions found", null);
            }
            AllSubscriptionResponseDto allSubscriptionResponseDto = new AllSubscriptionResponseDto();
            for (Subscription subscription : subscriptions) {
                SubscriptionResponse subscriptionResponse = new SubscriptionResponse();
                subscriptionResponse.setId(subscription.getId());
                subscriptionResponse.setName(subscription.getName());
                subscriptionResponse.setDescription(subscription.getDescription());
                subscriptionResponse.setPrice(subscription.getPrice());
                subscriptionResponse.setDurationInDays(subscription.getDurationInDays());
                UserSubscription userSubscription = userSubscriptionRepository.findUserSubscriptionByUserId(user.getId());
                if (userSubscription != null && userSubscription.getSubscriptionId().equals(subscription.getId())) {
                    subscriptionResponse.setActive(true);
                    long daysLeft = java.time.temporal.ChronoUnit.DAYS.between(LocalDate.now(), userSubscription.getEndDate());
                    subscriptionResponse.setDaysLeft((int) daysLeft);
                } else {
                    subscriptionResponse.setActive(false);
                }
                allSubscriptionResponseDto.getSubscriptions().add(subscriptionResponse);
            }
            return new GenericResponse<>(HttpConstants.SUCCESS, "Subscriptions fetched successfully", allSubscriptionResponseDto);
        } catch (Exception e) {
            log.error("Error fetching subscriptions: {}", e.getMessage(), e);
            return new GenericResponse<>(HttpConstants.FAILURE, "Error fetching subscriptions: " + e.getMessage(), null);
        }
    }

    @Override
    public GenericResponse<?> saveSubscription(CreateSubscriptionDto createSubscriptionDto) {
        try {
            Subscription subscription = new Subscription();
            subscription.setName(createSubscriptionDto.getName());
            subscription.setDescription(createSubscriptionDto.getDescription());
            subscription.setPrice(createSubscriptionDto.getPrice());
            subscription.setDurationInDays(createSubscriptionDto.getDurationInDays());
            Subscription savedSubscription = subscriptionRepository.save(subscription);
            return new GenericResponse<>(HttpConstants.SUCCESS, "Subscription saved successfully", savedSubscription);
        } catch (Exception e) {
            log.error("Error saving subscription: {}", e.getMessage(), e);
            return new GenericResponse<>(HttpConstants.FAILURE, "Error saving subscription: " + e.getMessage(), null);
        }
    }
}
