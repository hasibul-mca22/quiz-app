package com.mapmyfit.quiz_backend.subscription.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AllSubscriptionResponseDto {
    private List<SubscriptionResponse> subscriptions = new ArrayList<>();
}
