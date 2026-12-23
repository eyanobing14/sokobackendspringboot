package com.eyano.sokobackendspringboot.controllers;

import com.eyano.sokobackendspringboot.dto.CategoryDto;
import com.eyano.sokobackendspringboot.dto.ProductDto;
import com.eyano.sokobackendspringboot.entities.Order;
import com.eyano.sokobackendspringboot.repositories.OrderRepository;
import com.eyano.sokobackendspringboot.repositories.ProductVariantRepository;
import com.eyano.sokobackendspringboot.repositories.UserRepository;
import com.eyano.sokobackendspringboot.security.CurrentUserService;
import com.eyano.sokobackendspringboot.services.CategoryService;
import com.eyano.sokobackendspringboot.services.ProductService;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.HttpStatus;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class AdminAccessTest {

    private CurrentUserService currentUserService;
    private ProductService productService;
    private CategoryService categoryService;
    private OrderRepository orderRepository;
    private UserRepository userRepository;
    private ProductVariantRepository variantRepository;
    private HttpServletRequest request;

    private ProductController productController;
    private CategoryController categoryController;
    private AdminController adminController;

    @BeforeEach
    void setUp() {
        currentUserService = mock(CurrentUserService.class);
        productService = mock(ProductService.class);
        categoryService = mock(CategoryService.class);
        orderRepository = mock(OrderRepository.class);
        userRepository = mock(UserRepository.class);
        variantRepository = mock(ProductVariantRepository.class);
        request = mock(HttpServletRequest.class);

        productController = new ProductController(productService, currentUserService);
        categoryController = new CategoryController();
        ReflectionTestUtils.setField(categoryController, "categoryService", categoryService);
        ReflectionTestUtils.setField(categoryController, "currentUserService", currentUserService);
        adminController = new AdminController(currentUserService, userRepository, orderRepository, variantRepository);
    }

    private void adminRefuses(HttpStatus status) {
        doThrow(new ResponseStatusException(status, "refus")).when(currentUserService).requireAdmin(request);
    }

    @Test
    void productCreateUpdateDeleteRequireAdmin() {
        for (HttpStatus status : new HttpStatus[]{HttpStatus.UNAUTHORIZED, HttpStatus.FORBIDDEN}) {
            adminRefuses(status);

            ResponseStatusException e1 = assertThrows(ResponseStatusException.class,
                    () -> productController.createProduct(new ProductDto(), request));
            assertEquals(status, e1.getStatusCode());

            ResponseStatusException e2 = assertThrows(ResponseStatusException.class,
                    () -> productController.updateProduct(UUID.randomUUID(), new ProductDto(), request));
            assertEquals(status, e2.getStatusCode());

            ResponseStatusException e3 = assertThrows(ResponseStatusException.class,
                    () -> productController.deleteProduct(UUID.randomUUID(), request));
            assertEquals(status, e3.getStatusCode());
        }
        verify(productService, never()).addProduct(any());
        verify(productService, never()).updateProduct(any(), any());
        verify(productService, never()).deleteProduct(any());
    }

    @Test
    void categoryCreateUpdateDeleteRequireAdmin() {
        for (HttpStatus status : new HttpStatus[]{HttpStatus.UNAUTHORIZED, HttpStatus.FORBIDDEN}) {
            adminRefuses(status);

            ResponseStatusException e1 = assertThrows(ResponseStatusException.class,
                    () -> categoryController.createCategory(new CategoryDto(), request));
            assertEquals(status, e1.getStatusCode());

            ResponseStatusException e2 = assertThrows(ResponseStatusException.class,
                    () -> categoryController.updateCategory(new CategoryDto(), UUID.randomUUID(), request));
            assertEquals(status, e2.getStatusCode());

            ResponseStatusException e3 = assertThrows(ResponseStatusException.class,
                    () -> categoryController.deleteCategory(UUID.randomUUID(), request));
            assertEquals(status, e3.getStatusCode());
        }
        verify(categoryService, never()).createCategory(any());
        verify(categoryService, never()).updateCategory(any(), any());
        verify(categoryService, never()).deleteCategory(any());
    }

    @Test
    void adminRoutesRequireAdmin() {
        adminRefuses(HttpStatus.FORBIDDEN);

        assertThrows(ResponseStatusException.class, () -> adminController.getUsers(request));
        assertThrows(ResponseStatusException.class, () -> adminController.getOrders(request));
        assertThrows(ResponseStatusException.class, () -> adminController.getOrder(UUID.randomUUID(), request));
        assertThrows(ResponseStatusException.class,
                () -> adminController.updateOrderStatus(UUID.randomUUID(), Map.of("status", "SHIPPED"), request));

        verify(userRepository, never()).findAll();
        verify(orderRepository, never()).findAll();
    }

    @Test
    void adminCanUpdateOrderStatusAndInvalidStatusRefused() {
        UUID orderId = UUID.randomUUID();
        Order order = Order.builder().id(orderId).orderStatus("CONFIRMED").build();
        when(orderRepository.findById(orderId)).thenReturn(java.util.Optional.of(order));
        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));
        when(currentUserService.requireAdmin(request)).thenReturn(
                com.eyano.sokobackendspringboot.entities.User.builder().id(UUID.randomUUID()).role("ADMIN").build());

        ResponseStatusException bad = assertThrows(ResponseStatusException.class,
                () -> adminController.updateOrderStatus(orderId, Map.of("status", "INCONNU"), request));
        assertEquals(HttpStatus.BAD_REQUEST, bad.getStatusCode());

        Order updated = adminController.updateOrderStatus(orderId, Map.of("status", "SHIPPED"), request);
        assertEquals("SHIPPED", updated.getOrderStatus());
    }
}
