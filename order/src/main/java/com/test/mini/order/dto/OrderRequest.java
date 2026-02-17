package com.test.mini.order.dto;

import java.util.List;

public record  OrderRequest (String orderId, double totalPrice, List<OrderItemRequest> items){
    public record OrderItemRequest(String productId, int quantity){}
}
