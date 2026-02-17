package com.test.mini.order.config;

import lombok.AllArgsConstructor;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
@AllArgsConstructor
public class KafkaConfig {

    private final Environment environment;

    @Bean
    public NewTopic createOrderTopic() {
        return TopicBuilder.name(environment.getProperty("topic.name.order"))
                .partitions(3)
                .compact()
                .build();
    }

    @Bean
    public NewTopic createInventoryTopic() {
        return TopicBuilder.name(environment.getProperty("topic.name.inventory"))
                .partitions(3)
                .compact()
                .build();
    }

    @Bean
    public NewTopic createPaymentTopic() {
        return TopicBuilder.name(environment.getProperty("topic.name.payment"))
                .partitions(3)
                .compact()
                .build();
    }
}
