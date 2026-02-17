package com.test.mini.payments;

import com.test.mini.commons.entity.OrderEvent;
import com.test.mini.payments.service.OrderPaymentService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.kafka.annotation.EnableKafka;
import org.springframework.kafka.annotation.KafkaListener;

@SpringBootApplication
@ComponentScan(basePackages = "com.test.mini")
@EnableKafka
@Slf4j
@AllArgsConstructor
public class PaymentsApplication {
	private final OrderPaymentService orderPaymentService;

	public static void main(String[] args) {
		SpringApplication.run(PaymentsApplication.class, args);
	}

	@KafkaListener(topics = "${topic.name.order}")
	private void listener(OrderEvent order) {
		log.info("Order event Payments : {}",order);
		orderPaymentService.processPayment(order);
	}

}
