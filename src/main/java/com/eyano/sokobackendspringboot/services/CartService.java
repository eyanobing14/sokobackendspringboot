package com.eyano.sokobackendspringboot.services;

import com.eyano.sokobackendspringboot.auth.entities.User;
import com.eyano.sokobackendspringboot.dto.CartItemRequest;
import com.eyano.sokobackendspringboot.dto.CartResponse;
import com.eyano.sokobackendspringboot.dto.UpdateQuantityRequest;
import com.eyano.sokobackendspringboot.entities.Cart;
import com.eyano.sokobackendspringboot.entities.CartItem;
import com.eyano.sokobackendspringboot.entities.Product;
import com.eyano.sokobackendspringboot.entities.ProductVariant;
import com.eyano.sokobackendspringboot.exceptions.ResourceNotFoundException;
import com.eyano.sokobackendspringboot.repositories.CartRepository;
import com.eyano.sokobackendspringboot.repositories.ProductRepository;
import com.eyano.sokobackendspringboot.repositories.ProductVariantRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Transactional
public class CartService {

    @Autowired
    private CartRepository cartRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private ProductVariantRepository productVariantRepository;

    public Cart getOrCreateCart(User user) {
        return cartRepository.findByUser(user)
                .orElseGet(() -> {
                    Cart cart = Cart.builder()
                            .user(user)
                            .build();
                    return cartRepository.save(cart);
                });
    }

    public CartResponse getCart(User user) {
        Cart cart = getOrCreateCart(user);
        return buildCartResponse(cart);
    }

    public CartResponse addToCart(User user, CartItemRequest request) {
        Cart cart = getOrCreateCart(user);
        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException("Product not found"));
        ProductVariant variant = productVariantRepository.findById(request.getVariantId())
                .orElseThrow(() -> new ResourceNotFoundException("Product variant not found"));

        CartItem existingItem = cart.getItems().stream()
                .filter(item -> item.getVariant().getId().equals(request.getVariantId()))
                .findFirst()
                .orElse(null);

        if (existingItem != null) {
            existingItem.setQuantity(existingItem.getQuantity() + request.getQuantity());
        } else {
            CartItem newItem = CartItem.builder()
                    .cart(cart)
                    .product(product)
                    .variant(variant)
                    .quantity(request.getQuantity())
                    .price(product.getPrice().doubleValue())
                    .build();
            cart.getItems().add(newItem);
        }

        cartRepository.save(cart);
        return buildCartResponse(cart);
    }

    public CartResponse updateQuantity(User user, UUID variantId, UpdateQuantityRequest request) {
        Cart cart = getOrCreateCart(user);
        CartItem item = cart.getItems().stream()
                .filter(i -> i.getVariant().getId().equals(variantId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Cart item not found"));

        item.setQuantity(request.getQuantity());
        cartRepository.save(cart);
        return buildCartResponse(cart);
    }

    public CartResponse removeFromCart(User user, UUID variantId) {
        Cart cart = getOrCreateCart(user);
        cart.getItems().removeIf(item -> item.getVariant().getId().equals(variantId));
        cartRepository.save(cart);
        return buildCartResponse(cart);
    }

    public void clearCart(User user) {
        Cart cart = getOrCreateCart(user);
        cart.getItems().clear();
        cartRepository.save(cart);
    }

    private CartResponse buildCartResponse(Cart cart) {
        return CartResponse.builder()
                .id(cart.getId())
                .items(cart.getItems())
                .totalAmount(cart.getTotalAmount())
                .itemCount(cart.getItems().size())
                .build();
    }
}
