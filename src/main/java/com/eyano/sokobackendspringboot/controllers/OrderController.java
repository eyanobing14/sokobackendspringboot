package com.eyano.sokobackendspringboot.controllers;

import com.eyano.sokobackendspringboot.entities.*;
import com.eyano.sokobackendspringboot.repositories.*;
import com.eyano.sokobackendspringboot.security.CurrentUserService;
import com.eyano.sokobackendspringboot.services.CartService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.*;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderRepository orderRepository;
    private final AddressRepository addressRepository;
    private final ProductRepository productRepository;
    private final ProductVariantRepository variantRepository;
    private final CurrentUserService currentUserService;
    private final CartService cartService;

    public OrderController(OrderRepository orderRepository,
                           AddressRepository addressRepository,
                           ProductRepository productRepository,
                           ProductVariantRepository variantRepository,
                           CurrentUserService currentUserService,
                           CartService cartService) {
        this.orderRepository = orderRepository;
        this.addressRepository = addressRepository;
        this.productRepository = productRepository;
        this.variantRepository = variantRepository;
        this.currentUserService = currentUserService;
        this.cartService = cartService;
    }

    @PostMapping
    @Transactional
    public ResponseEntity<Order> checkout(@RequestBody Map<String, Object> body, HttpServletRequest request) {
        User user = currentUserService.requireUser(request);
        UUID addressId = parseUuid(body.get("addressId"), "Adresse invalide");
        Address address = addressRepository.findById(addressId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Adresse introuvable"));
        if (!address.getUser().getId().equals(user.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Adresse non autorisée");
        }

        Order order = Order.builder()
                .user(user)
                .orderDate(new Date())
                .orderStatus("CONFIRMED")
                .paymentMethod(body.get("paymentMethod") == null ? "card" : body.get("paymentMethod").toString())
                .shipmentTrackingNumber("SOKO-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(Locale.ROOT))
                .expectedDeliveryDate(parseDate(body.get("expectedDeliveryDate")))
                .discount(parseDecimal(body.get("discount")))
                .address(address)
                .build();

        List<OrderItem> items = new ArrayList<>();
        Map<UUID, Integer> requestedByVariant = new LinkedHashMap<>();
        Map<UUID, ProductVariant> variantsById = new LinkedHashMap<>();
        BigDecimal computedTotal = BigDecimal.ZERO;
        Object rawItems = body.get("orderItemRequests");
        if (rawItems instanceof List<?> list) {
            for (Object rawItem : list) {
                if (!(rawItem instanceof Map<?, ?> itemMap)) {
                    continue;
                }
                UUID productId = parseUuid(itemMap.get("productId"), "Produit invalide");
                UUID variantId = parseUuid(itemMap.get("productVariantId"), "Variante invalide");
                int quantity = parseInt(itemMap.get("quantity"), 0);
                if (quantity < 1) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Quantité invalide");
                }

                Product product = productRepository.findById(productId)
                        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Produit introuvable"));
                ProductVariant variant = variantRepository.findById(variantId)
                        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Variante introuvable"));
                if (variant.getProduct() == null || !variant.getProduct().getId().equals(product.getId())) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La variante n'appartient pas à ce produit");
                }

                BigDecimal price = variant.getPrice();
                if (price == null || price.compareTo(BigDecimal.ZERO) <= 0) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Prix du produit invalide");
                }
                computedTotal = computedTotal.add(price.multiply(BigDecimal.valueOf(quantity)));

                requestedByVariant.merge(variantId, quantity, Integer::sum);
                variantsById.put(variantId, variant);

                items.add(OrderItem.builder()
                        .order(order)
                        .product(product)
                        .variant(variant)
                        .quantity(quantity)
                        .price(price)
                        .build());
            }
        }
        if (items.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La commande ne contient aucun article");
        }

        // Le stock est controle et decremente par le serveur, jamais par le client
        for (Map.Entry<UUID, Integer> entry : requestedByVariant.entrySet()) {
            ProductVariant variant = variantsById.get(entry.getKey());
            int available = variant.getStockQuantity() == null ? 0 : variant.getStockQuantity();
            if (available < entry.getValue()) {
                throw new ResponseStatusException(HttpStatus.CONFLICT,
                        "Stock insuffisant pour la variante " + variant.getId() + " (disponible : " + available + ")");
            }
        }
        for (Map.Entry<UUID, Integer> entry : requestedByVariant.entrySet()) {
            ProductVariant variant = variantsById.get(entry.getKey());
            variant.setStockQuantity(variant.getStockQuantity() - entry.getValue());
            variantRepository.save(variant);
        }

        // Le total est toujours calcule par le serveur a partir des prix en base
        order.setTotalAmount(computedTotal);
        order.setOrderItemList(items);
        Order savedOrder = orderRepository.save(order);

        // La commande est enregistree : le panier de l'utilisateur est vide
        cartService.clear(user.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(savedOrder);
    }

    @GetMapping
    public List<Order> getOrders(HttpServletRequest request) {
        User user = currentUserService.requireUser(request);
        return orderRepository.findByUserIdOrderByOrderDateDesc(user.getId());
    }

    @GetMapping("/{id}")
    public Order getOrder(@PathVariable UUID id, HttpServletRequest request) {
        User user = currentUserService.requireUser(request);
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Commande introuvable"));
        if (!order.getUser().getId().equals(user.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Commande non autorisée");
        }
        return order;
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

    private BigDecimal parseDecimal(Object value) {
        try {
            return value == null ? BigDecimal.ZERO : new BigDecimal(value.toString());
        } catch (NumberFormatException e) {
            return BigDecimal.ZERO;
        }
    }

    private Date parseDate(Object value) {
        Date fallback = new Date(System.currentTimeMillis() + 7L * 24 * 60 * 60 * 1000);
        if (value == null) {
            return fallback;
        }
        try {
            return Date.from(Instant.parse(value.toString()));
        } catch (Exception ignored) {
            try {
                return Date.from(OffsetDateTime.parse(value.toString()).toInstant());
            } catch (Exception ignoredAgain) {
                return fallback;
            }
        }
    }
}
