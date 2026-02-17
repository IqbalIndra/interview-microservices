package com.test.mini.inventory.dto;

import com.test.mini.inventory.entity.Inventory;

import java.util.List;

public record InventoryWrapper(List<Inventory> inventories) {
}
