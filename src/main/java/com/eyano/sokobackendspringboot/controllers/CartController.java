package com.eyano.sokobackendspringboot.controllers;

import com.eyano.sokobackendspringboot.security.CurrentUserService;
import com.eyano.sokobackendspringboot.services.CartService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    private final CartService cartService;
    private final CurrentUserService currentUserService;

    public CartController(CartService cartService, CurrentUserService currentUserService) {
        this.cartService = cartService;
        this.currentUserService = currentUserService;
    }

    @GetMapping
    public Map<String, Object> getCart(HttpServletRequest request) {
        return cartService.getCart(currentUserService.getUserId(request));
    }

    @PostMapping("/items")
    public Map<String, Object> addItem(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        UUID userId = currentUserService.getUserId(request);
        UUID productId = parseUuid(body.get("productId"), "Produit invalide");
        UUID variantId = parseUuid(body.get("variantId"), "Variante invalide");
        int quantity = parseInt(body.get("quantity"), 1);
        return cartService.addItem(userId, productId, variantId, quantity);
    }

    @PutMapping("/items/{variantId}")
    public Map<String, Object> updateQuantity(@PathVariable UUID variantId,
                                              @RequestBody Map<String, Object> body,
                                              HttpServletRequest request) {
        UUID userId = currentUserService.getUserId(request);
        int quantity = parseInt(body.get("quantity"), 0);
        return cartService.updateQuantity(userId, variantId, quantity);
    }

    @DeleteMapping("/items/{variantId}")
    public Map<String, Object> removeItem(@PathVariable UUID variantId, HttpServletRequest request) {
        return cartService.removeItem(currentUserService.getUserId(request), variantId);
    }

    @DeleteMapping
    public ResponseEntity<Void> clearCart(HttpServletRequest request) {
        cartService.clear(currentUserService.getUserId(request));
        return ResponseEntity.noContent().build();
    }

    private UUID parseUuid(Object value, String message) {
        try {
            return UUID.fromString(value == null ? "" : value.toString());
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
        }
    }

    private int parseInt(Object value, int fallback) {
        try {
            return value == null ? fallback : Integer.parseInt(value.toString());
        } catch (NumberFormatException e) {
            return fallback;
        }
    }
}
