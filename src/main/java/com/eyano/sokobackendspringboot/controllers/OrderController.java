package com.eyano.sokobackendspringboot.controllers;

import com.eyano.sokobackendspringboot.auth.entities.User;
import com.eyano.sokobackendspringboot.dto.OrderRequest;
import com.eyano.sokobackendspringboot.entities.Order;
import com.eyano.sokobackendspringboot.services.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @PostMapping
    public ResponseEntity<Order> createOrder(
            @RequestBody OrderRequest orderRequest,
            @AuthenticationPrincipal User user) throws Exception {
        Order order = orderService.createOrder(orderRequest, user);
        return new ResponseEntity<>(order, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<Order>> getOrders(@AuthenticationPrincipal User user) {
        List<Order> orders = orderService.getOrdersByUser(user);
        return ResponseEntity.ok(orders);
    }

    @GetMapping("/{orderId}")
    public ResponseEntity<Order> getOrder(
            @PathVariable UUID orderId,
            @AuthenticationPrincipal User user) {
        Order order = orderService.getOrderById(orderId, user);
        return ResponseEntity.ok(order);
    }
}
