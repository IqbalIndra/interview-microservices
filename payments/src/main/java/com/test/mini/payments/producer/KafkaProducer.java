package com.test.mini.payments.producer;

import com.test.mini.commons.entity.OrderEvent;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class KafkaProducer {
    private final KafkaTemplate<String, OrderEvent> kafkaTemplate;
    private final String kafkaTopicPayment;

    public KafkaProducer(KafkaTemplate<String, OrderEvent> kafkaTemplate,
                         @Value("${topic.name.payment}") String kafkaTopicPayment) {
        this.kafkaTemplate = kafkaTemplate;
        this.kafkaTopicPayment = kafkaTopicPayment;
    }

    public void send(String key, OrderEvent payload) {
        log.debug("sending payload={}, key={}, topic={}", payload, key, kafkaTopicPayment);
        kafkaTemplate.send(kafkaTopicPayment, key, payload);
    }
}
