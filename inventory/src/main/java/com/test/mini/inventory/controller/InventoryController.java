package com.test.mini.inventory.controller;

import com.test.mini.inventory.dto.InventoryWrapper;
import com.test.mini.inventory.service.InventoryService;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@AllArgsConstructor
public class InventoryController {
    private final InventoryService inventoryService;

    @GetMapping("/inventory")
    public ResponseEntity<InventoryWrapper> getItems(){
        var items = new InventoryWrapper(inventoryService.findAll());
        return ResponseEntity.ok(items);
    }
}
