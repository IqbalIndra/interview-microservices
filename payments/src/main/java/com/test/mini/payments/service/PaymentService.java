package com.test.mini.payments.service;

import com.test.mini.commons.entity.OrderEvent;
import com.test.mini.commons.entity.StatusEvent;
import com.test.mini.payments.entity.Payment;
import com.test.mini.payments.entity.PaymentStatus;
import com.test.mini.payments.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class PaymentService {
    private final PaymentRepository paymentRepository;

    public Payment newPayment(OrderEvent event){
        Payment payment = Payment.of()
                .id("PAY-"+event.getOrderId())
                .orderId(event.getOrderId())
                .status(PaymentStatus.PENDING)
                .amount(event.getTotalPrices())
                .build();

        if(event.getTotalPrices() > 1000d){
            payment.setStatus(PaymentStatus.FAILED);
        }else{
            payment.setStatus(PaymentStatus.COMPLETED);
        }

        return paymentRepository.save(payment);
    }

    public void refundPayment(String orderId){
        Optional<Payment> optionalPayment = paymentRepository.findById("PAY-"+orderId);
        if(optionalPayment.isPresent()){
            Payment payment = optionalPayment.get();
            payment.setStatus(PaymentStatus.REFUNDED);
            paymentRepository.save(payment);
        }
    }
}
