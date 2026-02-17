package com.test.mini.order.controller;

import com.test.mini.order.dto.OrderRequest;
import com.test.mini.order.service.OrderService;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@AllArgsConstructor
public class OrderController {
    private final OrderService orderService;

    @PostMapping("/order")
    public ResponseEntity<?> processOrder(@RequestBody OrderRequest orderRequest){
        return ResponseEntity.ok(orderService.createOrder(orderRequest));
    }

    @GetMapping("/order")
    public ResponseEntity<?> listOrder(@RequestParam("start") int start,
                                       @RequestParam("limit") int limit){
        return ResponseEntity.ok(orderService.findOrder(start,limit));
    }

}
