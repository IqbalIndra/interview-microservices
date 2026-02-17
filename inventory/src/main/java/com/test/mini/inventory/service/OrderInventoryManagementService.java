package com.test.mini.inventory.service;

import com.test.mini.commons.entity.OrderEvent;
import com.test.mini.commons.entity.OrderItemEvent;
import com.test.mini.commons.entity.StatusEvent;
import com.test.mini.inventory.entity.Inventory;
import com.test.mini.inventory.exception.StockException;
import com.test.mini.inventory.producer.KafkaProducer;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
@AllArgsConstructor
public class OrderInventoryManagementService {
    private final InventoryService inventoryService;
    private final KafkaProducer kafkaProducer;


    public OrderEvent processInventoryRequest(OrderEvent orderEvent){
        if(orderEvent.getStockStatusEvent() == StatusEvent.NEW){
            return newOrderEvent(orderEvent);
        }else{
            return rollbackOrderEvent(orderEvent);
        }
    }

    private OrderEvent rollbackOrderEvent(OrderEvent order) {
        log.debug("rollback inventory request {} ", order.getOrderId());
        List<OrderItemEvent> rollbackStockItems = order.getItems();
        List<Inventory> currentStockItems = inventoryService.findByItemNumbers(
                rollbackStockItems.stream().map(OrderItemEvent::getProductId).collect(Collectors.toList()),
                true);

        if (currentStockItems.isEmpty()) {
            log.error("one of the items wasn't found on inventory rollback{}", order);
            throw new StockException("one of the items wasn't found on stock rollback" + order);
        }

        rollbackStock(rollbackStockItems, currentStockItems);

        return order;
    }

    private void rollbackStock(List<OrderItemEvent> itemsReceived, List<Inventory> currentStockItems) {
        List<Inventory> stockItemsUpdated = changeInventoryQuantity(itemsReceived, currentStockItems, false);
        inventoryService.saveAll(stockItemsUpdated);
    }

    private OrderEvent newOrderEvent(OrderEvent order) {
        log.debug("new stock request {} ", order.getOrderId());
        List<OrderItemEvent> newStockItems = new ArrayList<>(order.getItems());

        //check if all the items received are truly present in the DB
        List<Inventory> currentStockItems = inventoryService.findByItemNumbers(
                newStockItems.stream().map(OrderItemEvent::getProductId).collect(Collectors.toList()),
                true);
        if (!currentStockItems.isEmpty()) {
            //if all items received are present,
            //check if quantity of received stock items is bigger then current stock
            List<Inventory> stockItemsUpdated = reserveStock(newStockItems, currentStockItems);
            if (stockItemsUpdated.isEmpty()) {
                log.debug("stock reserve failed for order {} " +
                        "(quantity requested for one of the items exceeds stock)", order);
                order.setStockStatusEvent(StatusEvent.FAILED);
            } else {
                inventoryService.saveAll(stockItemsUpdated);
                order.setStockStatusEvent(StatusEvent.SUCCESS);
            }
        } else {
            order.setStockStatusEvent(StatusEvent.FAILED);
            log.debug("one of the items wasn't found on stock {}", order);
        }
        //kafkaProducer.send(order.getOrderId(), order);
        log.debug("new order result {} ", order);
        return order;
    }

    private List<Inventory> reserveStock(List<OrderItemEvent> itemsReceived, List<Inventory> currentStockItems) {
        return changeInventoryQuantity(itemsReceived, currentStockItems, true);
    }

    private List<Inventory> changeInventoryQuantity(List<OrderItemEvent> itemsReceived, List<Inventory> currentStockItems, boolean newOrder) {
        itemsReceived = new ArrayList<>(itemsReceived);
        itemsReceived.sort(Comparator.comparing(OrderItemEvent::getProductId));
        currentStockItems.sort(Comparator.comparing(Inventory::getItemNumber));
        List<Inventory> stockUpdated = List.copyOf(currentStockItems);

        for (int i = 0; i < itemsReceived.size(); i++) {
            //decrease quantity for new order
            if (newOrder) {
                if (itemsReceived.get(i).getQuantity() > currentStockItems.get(i).getQuantity()) {
                    return List.of();
                }
                stockUpdated.get(i).setQuantity(currentStockItems.get(i).getQuantity() - itemsReceived.get(i).getQuantity());
                //increase quantity for rollback
            } else {
                stockUpdated.get(i).setQuantity(currentStockItems.get(i).getQuantity() + itemsReceived.get(i).getQuantity());
            }
        }
        return stockUpdated;
    }
}
