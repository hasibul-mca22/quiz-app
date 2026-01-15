package com.mapmyfit.quiz_backend.subscription.service.impl;

import com.mapmyfit.quiz_backend.constants.HttpConstants;
import com.mapmyfit.quiz_backend.payload.GenericResponse;
import com.mapmyfit.quiz_backend.subscription.dtos.OrderResponseDto;
import com.mapmyfit.quiz_backend.subscription.entity.Subscription;
import com.mapmyfit.quiz_backend.subscription.entity.UserSubscription;
import com.mapmyfit.quiz_backend.subscription.repository.SubscriptionRepository;
import com.mapmyfit.quiz_backend.subscription.repository.UserSubscriptionRepository;
import com.mapmyfit.quiz_backend.subscription.service.SubscriptionService;
import com.mapmyfit.quiz_backend.subscription.service.UserSubscriptionService;
import com.mapmyfit.quiz_backend.user.entity.User;
import com.mapmyfit.quiz_backend.user.repository.UserRepository;
import com.razorpay.Order;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Optional;

@Service
@Slf4j
public class UserSubscriptionServiceImpl implements UserSubscriptionService {
    private final String razorpayKey;
    private final String razorpaySecret;
    private final String currency;

    private final SubscriptionService subscriptionService;
    private final UserSubscriptionRepository userSubscriptionRepository;
    private final SubscriptionRepository subscriptionRepository;
    private final UserRepository userRepository;

    public UserSubscriptionServiceImpl(@Value("${razorpay.key}") String razorpayKey, @Value("${razorpay.secret}") String razorpaySecret, @Value("${razorpay.currency}") String currency, SubscriptionService subscriptionService, UserSubscriptionRepository userSubscriptionRepository, SubscriptionRepository subscriptionRepository, UserRepository userRepository) {
        this.razorpayKey = razorpayKey;
        this.razorpaySecret = razorpaySecret;
        this.currency = currency;
        this.subscriptionService = subscriptionService;
        this.userSubscriptionRepository = userSubscriptionRepository;
        this.subscriptionRepository = subscriptionRepository;
        this.userRepository = userRepository;
    }


    @Override
    public GenericResponse<?> findUserSubscription(String userId) {
        try {
            UserSubscription subscriptionByUserId = userSubscriptionRepository.findUserSubscriptionByUserId(userId);
            if(subscriptionByUserId != null) {
                return new GenericResponse<>(HttpConstants.SUCCESS, "User subscription found", subscriptionByUserId);
            }
            return new GenericResponse<>(HttpConstants.FAILURE, "User subscription not found", null);
        } catch (Exception e) {
            log.error("Error while finding user subscription", e);
            return new GenericResponse<>(HttpConstants.FAILURE, "Error while finding user subscription", null);
        }
    }

    @Override
    public GenericResponse<?> createSubscription(String subscriptionId) {
        try {
            Optional<Subscription> subscription = subscriptionRepository.findById(subscriptionId);
            if(subscription.isEmpty()) {
                return new GenericResponse<>(HttpConstants.FAILURE, "Subscription not found", null);
            }
            RazorpayClient razorpayClient = new RazorpayClient(razorpayKey, razorpaySecret);
            JSONObject oderRequest = new JSONObject();
            oderRequest.put("amount", subscription.get().getPrice() * 100);
            oderRequest.put("currency", currency);
            oderRequest.put("receipt", "receipt#1");
            Order order = razorpayClient.orders.create(oderRequest);
            OrderResponseDto orderResponseDto = new OrderResponseDto(order);
            return new GenericResponse<>(HttpConstants.SUCCESS, "Subscription created successfully", orderResponseDto);
        } catch (Exception e) {
            log.error("Error while creating subscription", e);
            return new GenericResponse<>(HttpConstants.FAILURE, "Error while creating subscription", null);
        }
    }

    @Override
    public GenericResponse<?> verifyPayment(String orderId, String subscriptionId) {
        try {
            String email = SecurityContextHolder.getContext().getAuthentication().getName();
            User user = userRepository.findByEmail(email);
            RazorpayClient razorpayClient = new RazorpayClient(razorpayKey, razorpaySecret);
            Order order = razorpayClient.orders.fetch(orderId);
            OrderResponseDto orderResponseDto = new OrderResponseDto(order);
            if(!orderResponseDto.getStatus().equals("paid")) {
                return new GenericResponse<>(HttpConstants.FAILURE, "Payment not verified", null);
            }
            UserSubscription subscriptionByUserId = userSubscriptionRepository.findUserSubscriptionByUserId(user.getId());
            if(subscriptionByUserId != null) {
                return new GenericResponse<>(HttpConstants.FAILURE, "User already has a subscription", null);
            }
            UserSubscription userSubscription = new UserSubscription();
            userSubscription.setUserId(user.getId());
            userSubscription.setSubscriptionId(subscriptionId);
            userSubscription.setStartDate(LocalDate.now());
            userSubscription.setEndDate(LocalDate.now().plusDays(subscriptionRepository.findById(subscriptionId).get().getDurationInDays()));
            userSubscriptionRepository.save(userSubscription);
            return new GenericResponse<>(HttpConstants.SUCCESS, "Payment verified successfully", null);
        } catch (RazorpayException e) {
            log.error("Error while verifying payment", e);
            return new GenericResponse<>(HttpConstants.FAILURE, "Error while verifying payment", null);
        }
    }
}
