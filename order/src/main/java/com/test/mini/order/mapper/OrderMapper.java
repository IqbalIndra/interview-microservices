package com.test.mini.order.mapper;

import com.test.mini.commons.entity.OrderEvent;
import com.test.mini.commons.entity.OrderItemEvent;
import com.test.mini.commons.entity.StatusEvent;
import com.test.mini.order.dto.OrderResponse;
import com.test.mini.order.entity.Order;
import com.test.mini.order.entity.OrderItem;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class OrderMapper {

    public OrderResponse convertToResponse(Order order){
        return new OrderResponse(
                order.getOrderId(),
                order.getTotalAmount(),
                order.getStatus(),
                order.getOrderItems().stream().mapToInt(OrderItem::getQuantity)
                        .sum()

        );
    }

    public OrderEvent convertOrderToKafka(Order order){
        return new OrderEvent(order.getOrderId(),
                order.getOrderItems()
                        .stream()
                        .map(oi -> new OrderItemEvent(oi.getProductId(), oi.getQuantity()))
                        .toList(),
                order.getTotalAmount(),null,null);
    }

    public OrderEvent convertNewOrderToKafka(Order order){
        return new OrderEvent(order.getOrderId(),
                order.getOrderItems()
                        .stream()
                        .map(oi -> new OrderItemEvent(oi.getProductId(), oi.getQuantity()))
                        .toList(),
                order.getTotalAmount(), StatusEvent.NEW,StatusEvent.NEW);
    }
}
