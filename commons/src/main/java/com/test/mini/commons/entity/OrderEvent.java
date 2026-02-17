package com.test.mini.commons.entity;

import lombok.*;

import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
@Builder(builderMethodName = "of")
@ToString
public class OrderEvent{
    private String orderId;
    private List<OrderItemEvent> items;
    private double totalPrices;
    private StatusEvent stockStatusEvent;
    private StatusEvent paymentStatusEvent;
}
