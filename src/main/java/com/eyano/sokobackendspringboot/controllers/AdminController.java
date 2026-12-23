package com.eyano.sokobackendspringboot.controllers;

import com.eyano.sokobackendspringboot.entities.Order;
import com.eyano.sokobackendspringboot.entities.ProductVariant;
import com.eyano.sokobackendspringboot.entities.User;
import com.eyano.sokobackendspringboot.repositories.OrderRepository;
import com.eyano.sokobackendspringboot.repositories.ProductVariantRepository;
import com.eyano.sokobackendspringboot.repositories.UserRepository;
import com.eyano.sokobackendspringboot.security.CurrentUserService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private static final Set<String> ALLOWED_STATUSES =
            Set.of("PENDING", "CONFIRMED", "SHIPPED", "DELIVERED", "CANCELLED");

    private final CurrentUserService currentUserService;
    private final UserRepository userRepository;
    private final OrderRepository orderRepository;
    private final ProductVariantRepository variantRepository;

    public AdminController(CurrentUserService currentUserService,
                           UserRepository userRepository,
                           OrderRepository orderRepository,
                           ProductVariantRepository variantRepository) {
        this.currentUserService = currentUserService;
        this.userRepository = userRepository;
        this.orderRepository = orderRepository;
        this.variantRepository = variantRepository;
    }

    @GetMapping("/users")
    public List<User> getUsers(HttpServletRequest request) {
        currentUserService.requireAdmin(request);
        return userRepository.findAll();
    }

    @GetMapping("/orders")
    public List<Order> getOrders(HttpServletRequest request) {
        currentUserService.requireAdmin(request);
        return orderRepository.findAll();
    }

    @GetMapping("/orders/{id}")
    public Order getOrder(@PathVariable UUID id, HttpServletRequest request) {
        currentUserService.requireAdmin(request);
        return orderRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Commande introuvable"));
    }

    @PutMapping("/orders/{id}/status")
    @Transactional
    public Order updateOrderStatus(@PathVariable UUID id,
                                   @RequestBody Map<String, Object> body,
                                   HttpServletRequest request) {
        currentUserService.requireAdmin(request);
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Commande introuvable"));

        String status = body.get("orderStatus") != null
                ? body.get("orderStatus").toString().trim().toUpperCase()
                : (body.get("status") == null ? "" : body.get("status").toString().trim().toUpperCase());
        if (!ALLOWED_STATUSES.contains(status)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Statut invalide. Valeurs possibles : PENDING, CONFIRMED, SHIPPED, DELIVERED, CANCELLED");
        }

        boolean wasCancelled = "CANCELLED".equalsIgnoreCase(order.getOrderStatus());
        if ("CANCELLED".equals(status) && !wasCancelled && order.getOrderItemList() != null) {
            for (var item : order.getOrderItemList()) {
                ProductVariant variant = item.getVariant();
                if (variant != null) {
                    int current = variant.getStockQuantity() == null ? 0 : variant.getStockQuantity();
                    variant.setStockQuantity(current + item.getQuantity());
                    variantRepository.save(variant);
                }
            }
        }
        order.setOrderStatus(status);
        return orderRepository.save(order);
    }
}
