package com.eyano.sokobackendspringboot.services;

import com.eyano.sokobackendspringboot.entities.CartItem;
import com.eyano.sokobackendspringboot.entities.Product;
import com.eyano.sokobackendspringboot.entities.ProductVariant;
import com.eyano.sokobackendspringboot.entities.User;
import com.eyano.sokobackendspringboot.repositories.CartItemRepository;
import com.eyano.sokobackendspringboot.repositories.ProductRepository;
import com.eyano.sokobackendspringboot.repositories.ProductVariantRepository;
import com.eyano.sokobackendspringboot.repositories.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Service
public class CartService {

    private final CartItemRepository cartItemRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final ProductVariantRepository variantRepository;

    public CartService(CartItemRepository cartItemRepository,
                       UserRepository userRepository,
                       ProductRepository productRepository,
                       ProductVariantRepository variantRepository) {
        this.cartItemRepository = cartItemRepository;
        this.userRepository = userRepository;
        this.productRepository = productRepository;
        this.variantRepository = variantRepository;
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getCart(UUID userId) {
        return buildResponse(userId);
    }

    @Transactional
    public Map<String, Object> addItem(UUID userId, UUID productId, UUID variantId, int quantity) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Produit introuvable"));
        ProductVariant variant = variantRepository.findById(variantId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Variante introuvable"));
        if (variant.getProduct() == null || !variant.getProduct().getId().equals(product.getId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La variante n'appartient pas à ce produit");
        }
        if (quantity < 1) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Quantité invalide");
        }

        Optional<CartItem> existing = cartItemRepository.findByUserIdAndVariantId(userId, variantId);
        int requestedQuantity = quantity + existing.map(CartItem::getQuantity).orElse(0);
        ensureStockAvailable(variant, requestedQuantity);
        if (existing.isPresent()) {
            CartItem item = existing.get();
            item.setQuantity(item.getQuantity() + quantity);
            cartItemRepository.save(item);
        } else {
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Utilisateur introuvable"));
            cartItemRepository.save(CartItem.builder()
                    .user(user)
                    .product(product)
                    .variant(variant)
                    .quantity(quantity)
                    .build());
        }
        return buildResponse(userId);
    }

    @Transactional
    public Map<String, Object> updateQuantity(UUID userId, UUID variantId, int quantity) {
        cartItemRepository.findByUserIdAndVariantId(userId, variantId).ifPresent(item -> {
            if (quantity <= 0) {
                cartItemRepository.delete(item);
            } else {
                ensureStockAvailable(item.getVariant(), quantity);
                item.setQuantity(quantity);
                cartItemRepository.save(item);
            }
        });
        return buildResponse(userId);
    }

    @Transactional
    public Map<String, Object> removeItem(UUID userId, UUID variantId) {
        cartItemRepository.deleteByUserIdAndVariantId(userId, variantId);
        return buildResponse(userId);
    }

    @Transactional
    public void clear(UUID userId) {
        cartItemRepository.deleteByUserId(userId);
    }

    private void ensureStockAvailable(ProductVariant variant, int requestedQuantity) {
        int available = variant.getStockQuantity() == null ? 0 : variant.getStockQuantity();
        if (requestedQuantity > available) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Stock insuffisant pour la variante " + variant.getId() + " (disponible : " + available + ")");
        }
    }

    private Map<String, Object> buildResponse(UUID userId) {
        List<Map<String, Object>> items = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;

        for (CartItem entry : cartItemRepository.findByUserId(userId)) {
            Product product = entry.getProduct();
            ProductVariant variant = entry.getVariant();
            if (product == null || variant == null) {
                continue;
            }
            BigDecimal price = variant.getPrice();
            BigDecimal subTotal = price.multiply(BigDecimal.valueOf(entry.getQuantity()));

            Map<String, Object> item = new LinkedHashMap<>();
            item.put("product", product);
            item.put("variant", variant);
            item.put("quantity", entry.getQuantity());
            item.put("price", price);
            item.put("subTotal", subTotal);
            items.add(item);
            total = total.add(subTotal);
        }

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("id", userId.toString());
        response.put("items", items);
        response.put("totalAmount", total);
        return response;
    }
}
