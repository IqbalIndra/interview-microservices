package com.test.mini.inventory.config;

import com.test.mini.inventory.entity.Inventory;
import com.test.mini.inventory.service.InventoryService;
import lombok.AllArgsConstructor;
import org.springframework.core.env.Environment;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Component;

@Component
@AllArgsConstructor
public class DbDataInitializer {
    private final InventoryService inventoryService;
    private final Environment environment;
    private final MongoTemplate mongoTemplate;

    public void initData(){
        mongoTemplate.dropCollection(environment.getProperty("mongodb.collection.name"));
        for (int i = 1; i <=10 ; i++) {
            inventoryService.save(Inventory.of()
                    .itemNumber("product"+i)
                    .quantity(100)
                    .build()
            );
        }
    }
}