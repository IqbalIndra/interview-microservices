package com.test.mini.order.service;

import com.test.mini.commons.entity.OrderEvent;
import com.test.mini.commons.entity.StatusEvent;
import com.test.mini.order.entity.Order;
import com.test.mini.order.entity.OrderStatus;
import com.test.mini.order.exception.OrderException;
import com.test.mini.order.mapper.OrderMapper;
import com.test.mini.order.repository.OrderRepository;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Slf4j
@AllArgsConstructor
public class OrderManagementService {
    private final OrderRepository orderRepository;
    private final OrderMapper orderMapper;

    @Transactional
    public OrderEvent processOrder(OrderEvent inventoryOrder, OrderEvent paymentOrder) {
        Order order = orderRepository.findById(inventoryOrder.getOrderId()).orElseThrow(() -> {
            log.error("something is wrong, order {} should be available but isn't, " +
                    "if here, put a breakpoint to check it",inventoryOrder.getOrderId());
            return new OrderException("order not found");
        });

        var orderEvent = orderMapper.convertOrderToKafka(order);
        orderEvent.setStockStatusEvent(inventoryOrder.getStockStatusEvent());
        orderEvent.setPaymentStatusEvent(paymentOrder.getPaymentStatusEvent());

        if (orderEvent.getStockStatusEvent() == StatusEvent.SUCCESS &&
                orderEvent.getPaymentStatusEvent() == StatusEvent.SUCCESS) {
            log.debug("order succeeded {}", orderEvent);
            order.setStatus(OrderStatus.COMPLETED);
            orderRepository.save(order);
        }else if (orderEvent.getStockStatusEvent() == StatusEvent.FAILED &&
                orderEvent.getPaymentStatusEvent() == StatusEvent.FAILED){
            log.debug("order failed {}", order);
            order.setStatus(OrderStatus.FAILED);
            orderRepository.save(order);
        }else if(orderEvent.getPaymentStatusEvent() == StatusEvent.FAILED){
            orderEvent.setStockStatusEvent(StatusEvent.ROLLBACK);
        }else if(orderEvent.getStockStatusEvent() == StatusEvent.FAILED){
            //no Action
        }

        return orderEvent;
    }
}
