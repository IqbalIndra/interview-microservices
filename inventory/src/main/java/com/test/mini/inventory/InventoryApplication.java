package com.test.mini.inventory;

import com.test.mini.commons.entity.OrderEvent;
import com.test.mini.inventory.config.DbDataInitializer;
import com.test.mini.inventory.service.OrderInventoryManagementService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.kafka.annotation.EnableKafka;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@SpringBootApplication
@AllArgsConstructor
@EnableKafka
@ComponentScan(basePackages = "com.test.mini")
@Slf4j
public class InventoryApplication implements CommandLineRunner {

	private final DbDataInitializer dbDataInitializer;
	private final OrderInventoryManagementService orderInventoryManagementService;

	public static void main(String[] args) {
		SpringApplication.run(InventoryApplication.class, args);
	}

	@Override
	public void run(String... args) throws Exception {
		dbDataInitializer.initData();
	}

	@KafkaListener(topics = "${topic.name.order}")
	private void listener(OrderEvent order) {
		log.info("Order Event : {}",order);
		orderInventoryManagementService.processInventoryRequest(order);
	}
}
