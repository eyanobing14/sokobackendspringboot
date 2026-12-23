package com.eyano.sokobackendspringboot.services;

import com.eyano.sokobackendspringboot.entities.CartItem;
import com.eyano.sokobackendspringboot.entities.Product;
import com.eyano.sokobackendspringboot.entities.ProductVariant;
import com.eyano.sokobackendspringboot.entities.User;
import com.eyano.sokobackendspringboot.repositories.CartItemRepository;
import com.eyano.sokobackendspringboot.repositories.ProductRepository;
import com.eyano.sokobackendspringboot.repositories.ProductVariantRepository;
import com.eyano.sokobackendspringboot.repositories.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CartServiceTest {

    @Mock private CartItemRepository cartItemRepository;
    @Mock private UserRepository userRepository;
    @Mock private ProductRepository productRepository;
    @Mock private ProductVariantRepository variantRepository;

    @InjectMocks private CartService cartService;

    private UUID userId;
    private User user;
    private Product product;
    private ProductVariant variant;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
        user = User.builder().id(userId).email("u@test.local").build();
        product = Product.builder().id(UUID.randomUUID()).name("P").price(new BigDecimal("10")).build();
        variant = ProductVariant.builder().id(UUID.randomUUID()).product(product)
                .color("Noir").price(new BigDecimal("12.5")).stockQuantity(5).build();
    }

    private void stubProductAndVariant() {
        when(productRepository.findById(product.getId())).thenReturn(Optional.of(product));
        when(variantRepository.findById(variant.getId())).thenReturn(Optional.of(variant));
    }

    @Test
    void addNewItemSavesRowInDatabase() {
        stubProductAndVariant();
        when(cartItemRepository.findByUserIdAndVariantId(userId, variant.getId())).thenReturn(Optional.empty());
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(cartItemRepository.findByUserId(userId)).thenReturn(List.of(
                CartItem.builder().user(user).product(product).variant(variant).quantity(2).build()));

        Map<String, Object> result = cartService.addItem(userId, product.getId(), variant.getId(), 2);

        ArgumentCaptor<CartItem> captor = ArgumentCaptor.forClass(CartItem.class);
        verify(cartItemRepository).save(captor.capture());
        assertEquals(2, captor.getValue().getQuantity());
        assertEquals(userId, captor.getValue().getUser().getId());
        assertEquals(1, result.get("items") instanceof List<?> l ? l.size() : 0);
        assertEquals(0, new BigDecimal("25.0").compareTo((BigDecimal) result.get("totalAmount")));
    }

    @Test
    void addExistingItemIncrementsQuantity() {
        stubProductAndVariant();
        CartItem existing = CartItem.builder().id(UUID.randomUUID()).user(user).product(product)
                .variant(variant).quantity(2).build();
        when(cartItemRepository.findByUserIdAndVariantId(userId, variant.getId())).thenReturn(Optional.of(existing));
        when(cartItemRepository.findByUserId(userId)).thenReturn(List.of(existing));

        cartService.addItem(userId, product.getId(), variant.getId(), 3);

        ArgumentCaptor<CartItem> captor = ArgumentCaptor.forClass(CartItem.class);
        verify(cartItemRepository).save(captor.capture());
        assertEquals(5, captor.getValue().getQuantity());
    }

    @Test
    void rejectsVariantOfAnotherProduct() {
        Product other = Product.builder().id(UUID.randomUUID()).name("Autre").build();
        when(productRepository.findById(other.getId())).thenReturn(Optional.of(other));
        when(variantRepository.findById(variant.getId())).thenReturn(Optional.of(variant));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> cartService.addItem(userId, other.getId(), variant.getId(), 1));
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
        verify(cartItemRepository, never()).save(any());
    }

    @Test
    void rejectsInvalidQuantity() {
        stubProductAndVariant();
        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> cartService.addItem(userId, product.getId(), variant.getId(), 0));
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
    }

    @Test
    void rejectsAddWhenStockIsInsufficient() {
        stubProductAndVariant();
        when(cartItemRepository.findByUserIdAndVariantId(userId, variant.getId()))
                .thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> cartService.addItem(userId, product.getId(), variant.getId(), 6));

        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
        verify(cartItemRepository, never()).save(any());
    }

    @Test
    void countsExistingQuantityWhenCheckingStock() {
        stubProductAndVariant();
        CartItem existing = CartItem.builder().id(UUID.randomUUID()).user(user).product(product)
                .variant(variant).quantity(4).build();
        when(cartItemRepository.findByUserIdAndVariantId(userId, variant.getId()))
                .thenReturn(Optional.of(existing));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> cartService.addItem(userId, product.getId(), variant.getId(), 2));

        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
        verify(cartItemRepository, never()).save(any());
    }

    @Test
    void updateQuantityToZeroDeletesItem() {
        CartItem existing = CartItem.builder().id(UUID.randomUUID()).user(user).product(product)
                .variant(variant).quantity(2).build();
        when(cartItemRepository.findByUserIdAndVariantId(userId, variant.getId())).thenReturn(Optional.of(existing));
        when(cartItemRepository.findByUserId(userId)).thenReturn(List.of());

        cartService.updateQuantity(userId, variant.getId(), 0);

        verify(cartItemRepository).delete(existing);
    }

    @Test
    void updateQuantitySavesNewQuantity() {
        CartItem existing = CartItem.builder().id(UUID.randomUUID()).user(user).product(product)
                .variant(variant).quantity(2).build();
        when(cartItemRepository.findByUserIdAndVariantId(userId, variant.getId())).thenReturn(Optional.of(existing));
        when(cartItemRepository.findByUserId(userId)).thenReturn(List.of(existing));

        cartService.updateQuantity(userId, variant.getId(), 4);

        verify(cartItemRepository).save(existing);
        assertEquals(4, existing.getQuantity());
    }

    @Test
    void rejectsUpdateWhenStockIsInsufficient() {
        CartItem existing = CartItem.builder().id(UUID.randomUUID()).user(user).product(product)
                .variant(variant).quantity(2).build();
        when(cartItemRepository.findByUserIdAndVariantId(userId, variant.getId()))
                .thenReturn(Optional.of(existing));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> cartService.updateQuantity(userId, variant.getId(), 6));

        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
        assertEquals(2, existing.getQuantity());
        verify(cartItemRepository, never()).save(any());
    }

    @Test
    void removeAndClearUseTheDatabase() {
        when(cartItemRepository.findByUserId(userId)).thenReturn(List.of());
        cartService.removeItem(userId, variant.getId());
        verify(cartItemRepository).deleteByUserIdAndVariantId(userId, variant.getId());

        cartService.clear(userId);
        verify(cartItemRepository).deleteByUserId(userId);
    }

    @Test
    void emptyCartReturnsZeroTotal() {
        when(cartItemRepository.findByUserId(userId)).thenReturn(List.of());
        Map<String, Object> result = cartService.getCart(userId);
        assertEquals(List.of(), result.get("items"));
        assertEquals(0, BigDecimal.ZERO.compareTo((BigDecimal) result.get("totalAmount")));
    }
}
