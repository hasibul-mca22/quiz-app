package com.mapmyfit.quiz_backend.subscription.controller;

import com.mapmyfit.quiz_backend.constants.HttpConstants;
import com.mapmyfit.quiz_backend.exception.HttpException;
import com.mapmyfit.quiz_backend.payload.GenericResponse;
import com.mapmyfit.quiz_backend.subscription.dtos.CreateSubscriptionDto;
import com.mapmyfit.quiz_backend.subscription.service.SubscriptionService;
import com.mapmyfit.quiz_backend.subscription.service.UserSubscriptionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/subscription")
public class SubscriptionController {
    private final SubscriptionService subscriptionService;
    private final UserSubscriptionService userSubscriptionService;

    public SubscriptionController(SubscriptionService subscriptionService, UserSubscriptionService userSubscriptionService) {
        this.subscriptionService = subscriptionService;
        this.userSubscriptionService = userSubscriptionService;
    }

    @GetMapping("/all")
    public ResponseEntity<?> getAllSubscriptions() {
        try {
            GenericResponse<?> subscriptions = subscriptionService.getAllSubscriptions();
            if(subscriptions.getStatus().equals(HttpConstants.SUCCESS)) {
                return new ResponseEntity<>(subscriptions, HttpStatus.OK);
            }
            return new ResponseEntity<>(subscriptions, HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            throw new HttpException();
        }
    }

    @PostMapping("/create-subscription")
    public ResponseEntity<?> createSubscription(@Valid @RequestBody CreateSubscriptionDto createSubscriptionDto) {
        try {
            GenericResponse<?> response = subscriptionService.saveSubscription(createSubscriptionDto);
            if (response.getStatus().equals(HttpConstants.SUCCESS)) {
                return new ResponseEntity<>(response, HttpStatus.OK);
            }
            return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            throw new HttpException();
        }
    }

    @PostMapping("/create-order")
    public ResponseEntity<?> createOrder( @RequestParam String subscriptionId) {
        try {
            GenericResponse<?> response = userSubscriptionService.createSubscription(subscriptionId);
            if (response.getStatus().equals(HttpConstants.SUCCESS)) {
                return new ResponseEntity<>(response, HttpStatus.OK);
            }
            return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            throw new HttpException();
        }
    }

    @PostMapping("/verify-payment")
    public ResponseEntity<?> verifyPayment(@RequestParam String orderId, @RequestParam String subscriptionId) {
        try {
            GenericResponse<?> response = userSubscriptionService.verifyPayment(orderId, subscriptionId);
            if (response.getStatus().equals(HttpConstants.SUCCESS)) {
                return new ResponseEntity<>(response, HttpStatus.OK);
            }
            return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            throw new HttpException();
        }
    }
}
