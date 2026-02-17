package com.test.mini.payments.service;

import com.test.mini.commons.entity.OrderEvent;
import com.test.mini.commons.entity.StatusEvent;
import com.test.mini.payments.entity.Payment;
import com.test.mini.payments.entity.PaymentStatus;
import com.test.mini.payments.producer.KafkaProducer;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;


@Service
@AllArgsConstructor
public class OrderPaymentService {
    private final PaymentService paymentService;
    private final KafkaProducer kafkaProducer;

    public OrderEvent processPayment(OrderEvent event){
        if(event.getStockStatusEvent() == StatusEvent.NEW){
            return newOrder(event);
        }else if(event.getStockStatusEvent() == StatusEvent.ROLLBACK){
            paymentService.refundPayment(event.getOrderId());
        }

        return event;
    }

    private OrderEvent newOrder(OrderEvent event) {
        Payment payment = paymentService.newPayment(event);
        if(payment.getStatus() == PaymentStatus.COMPLETED){
            event.setPaymentStatusEvent(StatusEvent.SUCCESS);
        }else if(payment.getStatus() == PaymentStatus.FAILED){
            event.setPaymentStatusEvent(StatusEvent.FAILED);
        }

        kafkaProducer.send(event.getOrderId(), event);
        return event;
    }
}
