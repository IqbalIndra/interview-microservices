package com.test.mini.order;

import com.test.mini.commons.entity.OrderEvent;
import com.test.mini.order.service.OrderManagementService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.common.serialization.Serde;
import org.apache.kafka.common.serialization.Serdes;
import org.apache.kafka.streams.StreamsBuilder;
import org.apache.kafka.streams.kstream.*;
import org.apache.kafka.streams.state.KeyValueBytesStoreSupplier;
import org.apache.kafka.streams.state.Stores;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.core.env.Environment;
import org.springframework.kafka.annotation.EnableKafkaStreams;
import org.springframework.kafka.support.serializer.JsonSerde;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.time.Duration;
import java.util.UUID;
import java.util.concurrent.Executor;

@SpringBootApplication
@ComponentScan(basePackages = {"com.test.mini"})
@EnableKafkaStreams
@Slf4j
@EnableAsync
public class OrderApplication {
	private final Environment environment;
	private final OrderManagementService orderManagementService;

	public OrderApplication(Environment environment, OrderManagementService orderManagementService) {
		this.environment = environment;
		this.orderManagementService = orderManagementService;
		System.setProperty("spring.kafka.streams.state-dir", "/tmp/kafka-streams/"+ UUID.randomUUID());
	}

	public static void main(String[] args) {
		SpringApplication.run(OrderApplication.class, args);
	}

	@Bean
	public KStream<String, OrderEvent> kStreamOrder(StreamsBuilder builder) {
		Serde<String> stringSerde = Serdes.String();
		JsonSerde<OrderEvent> orderJsonSerde = new JsonSerde<>(OrderEvent.class);

		KStream<String, OrderEvent> orderStockStream = builder.stream(environment.getProperty("topic.name.inventory"),
				Consumed.with(stringSerde, orderJsonSerde));
		KStream<String, OrderEvent> orderPaymentStream = builder.stream(environment.getProperty("topic.name.payment"),
				Consumed.with(stringSerde, orderJsonSerde));


		orderStockStream.join(orderPaymentStream, orderManagementService::processOrder, JoinWindows.of(Duration.ofSeconds(10)),
						StreamJoined.with(stringSerde, orderJsonSerde, orderJsonSerde))
				.peek((s, entityJoin) -> log.info("order joined: {}",entityJoin))
				.to(environment.getProperty("topic.name.order"));

		return orderStockStream;
	}
}
