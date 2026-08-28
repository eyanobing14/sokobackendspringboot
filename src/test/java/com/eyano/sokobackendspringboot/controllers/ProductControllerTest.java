package com.eyano.sokobackendspringboot.controllers;

import com.eyano.sokobackendspringboot.dto.ProductDto;
import com.eyano.sokobackendspringboot.entities.Product;
import com.eyano.sokobackendspringboot.exceptions.ResourceNotFoundException;
import com.eyano.sokobackendspringboot.services.ProductService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.test.context.support.WithMockUser;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductControllerTest {

    @Mock
    private ProductService productService;

    @InjectMocks
    private ProductController productController;

    private Product product;
    private ProductDto productDto;
    private UUID productId;
    private String slug;

    @BeforeEach
    void setUp() {
        productId = UUID.randomUUID();
        slug = "test-product";

        product = new Product();
        product.setId(productId);
        product.setName("Produit de test");

        productDto = new ProductDto();
        productDto.setId(productId);
        productDto.setName("Produit de test");
        productDto.setSlug(slug);

        System.out.println("Configuration du test pour ID : " + productId + ", Slug : " + slug);
    }

    @Test
    @WithMockUser(username = "testuser", roles = {"USER"})
    void getAllProducts_withSlug_shouldReturnSingleProduct() {
        System.out.println("Exécution du test getAllProducts avec slug");
        when(productService.getProductBySlug(slug)).thenReturn(productDto);
        ResponseEntity<List<ProductDto>> response = productController.getAllProducts(null, null, slug);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(1, response.getBody().size());
        assertEquals(productDto, response.getBody().get(0));
        verify(productService, times(1)).getProductBySlug(slug);
        verify(productService, never()).getAllProducts(any(), any());
    }

    @Test
    @WithMockUser(username = "testuser", roles = {"USER"})
    void getAllProducts_withCategoryAndType_shouldReturnProductList() {
        System.out.println("Exécution du test getAllProducts avec categoryId et typeId");
        UUID categoryId = UUID.randomUUID();
        UUID typeId = UUID.randomUUID();
        List<ProductDto> products = Arrays.asList(productDto);
        when(productService.getAllProducts(categoryId, typeId)).thenReturn(products);
        ResponseEntity<List<ProductDto>> response = productController.getAllProducts(categoryId, typeId, null);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(products, response.getBody());
        assertEquals(1, response.getBody().size());
        verify(productService, times(1)).getAllProducts(categoryId, typeId);
        verify(productService, never()).getProductBySlug(anyString());
    }

    @Test
    @WithMockUser(username = "testuser", roles = {"USER"})
    void getProductBySlug_shouldReturnProduct() {
        System.out.println("Exécution du test getProductBySlug");
        when(productService.getProductBySlug(slug)).thenReturn(productDto);
        ResponseEntity<ProductDto> response = productController.getProductBySlug(slug);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(productDto, response.getBody());
        verify(productService, times(1)).getProductBySlug(slug);
    }

    @Test
    @WithMockUser(username = "testuser", roles = {"USER"})
    void getProductBySlug_shouldReturnNotFound() {
        System.out.println("Exécution du test getProductBySlug avec slug invalide");
        when(productService.getProductBySlug(slug)).thenThrow(new ResourceNotFoundException("Produit non trouvé"));
        ResponseEntity<ProductDto> response = productController.getProductBySlug(slug);
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNull(response.getBody());
        verify(productService, times(1)).getProductBySlug(slug);
    }

    @Test
    @WithMockUser(username = "testuser", roles = {"USER"})
    void getProductById_shouldReturnProduct() {
        System.out.println("Exécution du test getProductById");
        when(productService.getProductById(productId)).thenReturn(productDto);
        ResponseEntity<ProductDto> response = productController.getProductById(productId);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(productDto, response.getBody());
        verify(productService, times(1)).getProductById(productId);
    }

    @Test
    @WithMockUser(username = "testuser", roles = {"USER"})
    void getProductById_shouldReturnNotFound() {
        System.out.println("Exécution du test getProductById avec ID invalide");
        when(productService.getProductById(productId)).thenThrow(new ResourceNotFoundException("Produit non trouvé"));
        ResponseEntity<ProductDto> response = productController.getProductById(productId);
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNull(response.getBody());
        verify(productService, times(1)).getProductById(productId);
    }

    @Test
    @WithMockUser(username = "testuser", roles = {"USER"})
    void createProduct_shouldReturnCreatedProduct() {
        System.out.println("Exécution du test createProduct");
        when(productService.addProduct(any(ProductDto.class))).thenReturn(product);
        ResponseEntity<Product> response = productController.createProduct(productDto);
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(product, response.getBody());
        verify(productService, times(1)).addProduct(any(ProductDto.class));
    }

    @Test
    @WithMockUser(username = "testuser", roles = {"USER"})
    void createProduct_shouldReturnNotFound() {
        System.out.println("Exécution du test createProduct avec ResourceNotFoundException");
        when(productService.addProduct(any(ProductDto.class))).thenThrow(new ResourceNotFoundException("Catégorie non trouvée"));
        ResponseEntity<Product> response = productController.createProduct(productDto);
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNull(response.getBody());
        verify(productService, times(1)).addProduct(any(ProductDto.class));
    }

    @Test
    @WithMockUser(username = "testuser", roles = {"USER"})
    void createProduct_shouldReturnBadRequest() {
        System.out.println("Exécution du test createProduct avec IllegalArgumentException");
        when(productService.addProduct(any(ProductDto.class))).thenThrow(new IllegalArgumentException("Données invalides"));
        ResponseEntity<Product> response = productController.createProduct(productDto);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNull(response.getBody());
        verify(productService, times(1)).addProduct(any(ProductDto.class));
    }

    @Test
    @WithMockUser(username = "testuser", roles = {"USER"})
    void updateProduct_shouldReturnUpdatedProduct() {
        System.out.println("Exécution du test updateProduct");
        when(productService.updateProduct(any(ProductDto.class))).thenReturn(product);
        ResponseEntity<Product> response = productController.updateProduct(productDto);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(product, response.getBody());
        verify(productService, times(1)).updateProduct(any(ProductDto.class));
    }

    @Test
    @WithMockUser(username = "testuser", roles = {"USER"})
    void updateProduct_shouldReturnNotFound() {
        System.out.println("Exécution du test updateProduct avec ResourceNotFoundException");
        when(productService.updateProduct(any(ProductDto.class))).thenThrow(new ResourceNotFoundException("Produit non trouvé"));
        ResponseEntity<Product> response = productController.updateProduct(productDto);
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNull(response.getBody());
        verify(productService, times(1)).updateProduct(any(ProductDto.class));
    }

    @Test
    @WithMockUser(username = "testuser", roles = {"USER"})
    void updateProduct_shouldReturnConflict() {
        System.out.println("Exécution du test updateProduct avec conflit");
        when(productService.updateProduct(any(ProductDto.class))).thenThrow(new RuntimeException("Concurrent modification detected"));
        ResponseEntity<Product> response = productController.updateProduct(productDto);
        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertNull(response.getBody());
        verify(productService, times(1)).updateProduct(any(ProductDto.class));
    }

    @Test
    @WithMockUser(username = "testuser", roles = {"USER"})
    void updateProductById_shouldReturnUpdatedProduct() {
        System.out.println("Exécution du test updateProductById");
        when(productService.updateProduct(any(ProductDto.class))).thenReturn(product);
        ResponseEntity<Product> response = productController.updateProductById(productId, productDto);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(product, response.getBody());
        verify(productService, times(1)).updateProduct(any(ProductDto.class));
        assertEquals(productId, productDto.getId()); // Vérifie que l'ID a été défini
    }

    @Test
    @WithMockUser(username = "testuser", roles = {"USER"})
    void deleteProduct_shouldReturnNoContent() {
        System.out.println("Exécution du test deleteProduct");
        doNothing().when(productService).deleteProduct(productId);
        ResponseEntity<Void> response = productController.deleteProduct(productId);
        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        verify(productService, times(1)).deleteProduct(productId);
    }

    @Test
    @WithMockUser(username = "testuser", roles = {"USER"})
    void deleteProduct_shouldReturnNotFound() {
        System.out.println("Exécution du test deleteProduct avec ResourceNotFoundException");
        doThrow(new ResourceNotFoundException("Produit non trouvé")).when(productService).deleteProduct(productId);
        ResponseEntity<Void> response = productController.deleteProduct(productId);
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        verify(productService, times(1)).deleteProduct(productId);
    }
}