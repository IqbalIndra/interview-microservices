package com.test.mini.commons.entity;

import lombok.*;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder(builderMethodName = "of")
@ToString
public class OrderItemEvent {
    private String productId;
    private long quantity;
}
