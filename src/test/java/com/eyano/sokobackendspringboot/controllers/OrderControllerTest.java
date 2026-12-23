package com.eyano.sokobackendspringboot.controllers;

import com.eyano.sokobackendspringboot.entities.*;
import com.eyano.sokobackendspringboot.repositories.*;
import com.eyano.sokobackendspringboot.security.CurrentUserService;
import com.eyano.sokobackendspringboot.services.CartService;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderControllerTest {

    @Mock private OrderRepository orderRepository;
    @Mock private AddressRepository addressRepository;
    @Mock private ProductRepository productRepository;
    @Mock private ProductVariantRepository variantRepository;
    @Mock private CurrentUserService currentUserService;
    @Mock private CartService cartService;
    @Mock private HttpServletRequest request;

    @InjectMocks private OrderController controller;

    private User user;
    private Address address;
    private Product product;
    private ProductVariant variant;

    @BeforeEach
    void setUp() {
        user = User.builder().id(UUID.randomUUID()).email("u@test.local").role("USER").build();
        address = Address.builder().id(UUID.randomUUID()).user(user)
                .street("Rue 1").city("Goma").state("NK").zipCode("000").build();
        product = Product.builder().id(UUID.randomUUID()).name("P").price(new BigDecimal("10")).build();
        variant = ProductVariant.builder().id(UUID.randomUUID()).product(product)
                .color("Noir").stockQuantity(5).price(new BigDecimal("12.5")).build();
    }

    private Map<String, Object> body(Object addressId, List<Map<String, Object>> items, Object totalAmount) {
        Map<String, Object> body = new HashMap<>();
        body.put("addressId", addressId);
        body.put("totalAmount", totalAmount);
        body.put("paymentMethod", "card");
        body.put("orderItemRequests", items);
        return body;
    }

    private Map<String, Object> item(Product p, ProductVariant v, int quantity) {
        Map<String, Object> item = new HashMap<>();
        item.put("productId", p.getId().toString());
        item.put("productVariantId", v.getId().toString());
        item.put("quantity", quantity);
        return item;
    }

    private void stubCommon() {
        lenient().when(currentUserService.requireUser(request)).thenReturn(user);
        lenient().when(addressRepository.findById(address.getId())).thenReturn(Optional.of(address));
        lenient().when(productRepository.findById(product.getId())).thenReturn(Optional.of(product));
        lenient().when(variantRepository.findById(variant.getId())).thenReturn(Optional.of(variant));
        lenient().when(orderRepository.save(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    @Test
    void totalIsComputedByServerAndClientTotalIgnored() {
        stubCommon();
        List<Map<String, Object>> items = List.of(item(product, variant, 2));

        ResponseEntity<Order> response = controller.checkout(body(address.getId(), items, 1), request);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        Order order = response.getBody();
        assertNotNull(order);
        assertEquals(0, new BigDecimal("25.0").compareTo(order.getTotalAmount()));
        assertEquals("CONFIRMED", order.getOrderStatus());
        assertEquals(1, order.getOrderItemList().size());
        assertEquals(0, new BigDecimal("12.5").compareTo(order.getOrderItemList().get(0).getPrice()));
    }

    @Test
    void stockIsDecrementedAndCartCleared() {
        stubCommon();
        controller.checkout(body(address.getId(), List.of(item(product, variant, 2)), 1), request);

        assertEquals(3, variant.getStockQuantity());
        verify(variantRepository).save(variant);
        verify(cartService).clear(user.getId());
    }

    @Test
    void rejectsInsufficientStockWithoutChangingAnything() {
        stubCommon();
        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> controller.checkout(body(address.getId(), List.of(item(product, variant, 6)), 1), request));

        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
        assertEquals(5, variant.getStockQuantity());
        verify(variantRepository, never()).save(any());
        verify(orderRepository, never()).save(any());
        verify(cartService, never()).clear(any());
    }

    @Test
    void rejectsDuplicateLinesExceedingStock() {
        stubCommon();
        List<Map<String, Object>> items = List.of(item(product, variant, 3), item(product, variant, 3));
        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> controller.checkout(body(address.getId(), items, 1), request));

        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
        assertEquals(5, variant.getStockQuantity());
        verify(cartService, never()).clear(any());
    }

    @Test
    void rejectsVariantFromAnotherProduct() {
        Product otherProduct = Product.builder().id(UUID.randomUUID()).name("Autre").price(BigDecimal.TEN).build();
        when(currentUserService.requireUser(request)).thenReturn(user);
        when(addressRepository.findById(address.getId())).thenReturn(Optional.of(address));
        when(productRepository.findById(otherProduct.getId())).thenReturn(Optional.of(otherProduct));
        when(variantRepository.findById(variant.getId())).thenReturn(Optional.of(variant));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> controller.checkout(body(address.getId(), List.of(item(otherProduct, variant, 1)), 1), request));

        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
        verify(orderRepository, never()).save(any());
    }

    @Test
    void rejectsForeignAddress() {
        User other = User.builder().id(UUID.randomUUID()).email("o@test.local").role("USER").build();
        Address foreign = Address.builder().id(UUID.randomUUID()).user(other)
                .street("x").city("y").state("z").zipCode("0").build();
        when(currentUserService.requireUser(request)).thenReturn(user);
        when(addressRepository.findById(foreign.getId())).thenReturn(Optional.of(foreign));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> controller.checkout(body(foreign.getId(), List.of(item(product, variant, 1)), 1), request));

        assertEquals(HttpStatus.FORBIDDEN, ex.getStatusCode());
    }

    @Test
    void rejectsEmptyOrder() {
        when(currentUserService.requireUser(request)).thenReturn(user);
        when(addressRepository.findById(address.getId())).thenReturn(Optional.of(address));

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> controller.checkout(body(address.getId(), List.of(), 50), request));

        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
        verify(orderRepository, never()).save(any());
    }

    @Test
    void rejectsZeroQuantity() {
        stubCommon();
        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> controller.checkout(body(address.getId(), List.of(item(product, variant, 0)), 1), request));

        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
        assertEquals(5, variant.getStockQuantity());
    }
}
