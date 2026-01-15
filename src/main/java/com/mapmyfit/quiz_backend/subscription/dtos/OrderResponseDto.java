package com.mapmyfit.quiz_backend.subscription.dtos;

import com.razorpay.Order;
import lombok.Data;

@Data
public class OrderResponseDto {
    private String orderId;
    private int amount;
    private String currency;
    private String status;

    public OrderResponseDto() {
    }
    
    public OrderResponseDto(Order order) {
        this.orderId = order.get("id");
        this.amount = order.get("amount");
        this.currency = order.get("currency");
        this.status = order.get("status");
    }
}
