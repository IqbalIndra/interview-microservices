package com.test.mini.inventory.producer;

import com.test.mini.commons.entity.OrderEvent;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.env.Environment;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@AllArgsConstructor
@Slf4j
public class KafkaProducer {
    private final KafkaTemplate<String, OrderEvent> kafkaTemplate;
    private final Environment environment;

    public void send(String key,OrderEvent payload){
        kafkaTemplate.send(environment.getProperty("topic.name.inventory"),key,payload);
    }
}
