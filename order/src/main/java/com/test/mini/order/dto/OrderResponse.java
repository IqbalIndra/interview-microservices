package com.test.mini.order.dto;

import com.test.mini.order.entity.OrderStatus;

public record OrderResponse (String orderId, double totalPrice, OrderStatus status, int totalItems){
}
