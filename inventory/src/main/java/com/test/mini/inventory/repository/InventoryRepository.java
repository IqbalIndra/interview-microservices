package com.test.mini.inventory.repository;

import com.test.mini.inventory.entity.Inventory;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface InventoryRepository extends MongoRepository<Inventory,String> {
    List<Inventory> findByItemNumberIn(List<String> itemNumbers);
}
