package com.test.mini.inventory.service;

import com.test.mini.inventory.entity.Inventory;
import com.test.mini.inventory.exception.InventoryException;
import com.test.mini.inventory.repository.InventoryRepository;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
@AllArgsConstructor
public class InventoryService {
    private final InventoryRepository inventoryRepository;

    public List<Inventory> findByItemNumbers(List<String> itemNumbers,boolean matchAll){
        if (itemNumbers.isEmpty()) {
            log.error("no item number passed");
            throw new InventoryException("no Item number passed");
        }
        List<Inventory> itemList = inventoryRepository.findByItemNumberIn(itemNumbers);
        if (!matchAll) return itemList;

        if (itemList.size()==itemNumbers.size()) return itemList;
        log.debug("no StockItem found for item numbers {}", itemNumbers);
        return List.of();
    }

    public <S extends Inventory> S save(S entity) {
        return inventoryRepository.save(entity);
    }

    public <S extends Inventory> List<S> saveAll(Iterable<S> entities) {
        return inventoryRepository.saveAll(entities);
    }

    public List<Inventory> findAll(){
        return inventoryRepository.findAll();
    }
}
