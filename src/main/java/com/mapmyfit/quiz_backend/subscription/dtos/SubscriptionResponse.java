package com.mapmyfit.quiz_backend.subscription.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SubscriptionResponse {
    private String id;
    private String name;
    private String description;
    private double price;
    private int durationInDays;
    private boolean active;
    private int daysLeft;
}
