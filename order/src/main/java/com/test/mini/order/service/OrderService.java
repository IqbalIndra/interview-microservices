package com.test.mini.order.service;

import com.test.mini.order.dto.OrderRequest;
import com.test.mini.order.dto.OrderResponse;
import com.test.mini.order.entity.Order;
import com.test.mini.order.entity.OrderItem;
import com.test.mini.order.entity.OrderStatus;
import com.test.mini.order.mapper.OrderMapper;
import com.test.mini.order.producer.KafkaProducer;
import com.test.mini.order.repository.OrderRepository;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class OrderService {
    private final OrderRepository orderRepository;
    private final OrderMapper orderMapper;
    private final KafkaProducer kafkaProducer;

    public OrderResponse createOrder(OrderRequest orderRequest){
        if(orderRequest.items().isEmpty()){
            System.out.println("Items cannot be null!");
            return null;
        }
        var order = Order.of()
                .orderId(orderRequest.orderId())
                .status(OrderStatus.PROCESSING)
                .orderItems(new ArrayList<>())
                .totalAmount(orderRequest.totalPrice())
                .build();

        for(OrderRequest.OrderItemRequest itemRequest : orderRequest.items()){
            order.addItem(OrderItem.of()
                            .productId(itemRequest.productId())
                            .quantity(itemRequest.quantity())
                    .build()
            );
        }
        order = orderRepository.save(order);
        kafkaProducer.sendOrder(order.getOrderId(), orderMapper.convertNewOrderToKafka(order));

        return orderMapper.convertToResponse(order);
    }

    public List<OrderResponse> findOrder(int start, int limit){
        Pageable pageable = PageRequest.of(start, limit);
        Page<Order> orderListPage = orderRepository.findAll(pageable);

        return orderListPage.stream()
                .map(orderMapper::convertToResponse)
                .collect(Collectors.toList());
    }
}
