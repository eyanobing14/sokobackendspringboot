package com.eyano.sokobackendspringboot.controllers;

import com.eyano.sokobackendspringboot.dto.ProductDto;
import com.eyano.sokobackendspringboot.entities.Product;
import com.eyano.sokobackendspringboot.security.CurrentUserService;
import com.eyano.sokobackendspringboot.services.ProductService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping({"/api/products", "/api/product"})
public class ProductController {
    private final ProductService productService;
    private final CurrentUserService currentUserService;

    @Autowired
    public ProductController(ProductService productService, CurrentUserService currentUserService) {
        this.productService = productService;
        this.currentUserService = currentUserService;
    }

    @GetMapping
    public List<Product> getAllProducts(
            @RequestParam(required = false) UUID categoryId,
            @RequestParam(required = false) UUID typeId,
            @RequestParam(required = false) String slug,
            @RequestParam(required = false) String q) {
        return productService.filterProducts(categoryId, typeId, slug, q);
    }

    @GetMapping("/search")
    public List<Product> searchProducts(@RequestParam("q") String query) {
        return productService.filterProducts(null, null, null, query);
    }

    @GetMapping("/{id}")
    public Product getProduct(@PathVariable("id") String idOrSlug) {
        return productService.getProduct(idOrSlug);
    }

    @PostMapping
    public ResponseEntity<Product> createProduct(@RequestBody ProductDto productDto, HttpServletRequest request) {
        currentUserService.requireAdmin(request);
        Product product = productService.addProduct(productDto);
        return new ResponseEntity<>(product, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public Product updateProduct(@PathVariable UUID id, @RequestBody ProductDto productDto, HttpServletRequest request) {
        currentUserService.requireAdmin(request);
        return productService.updateProduct(id, productDto);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable UUID id, HttpServletRequest request) {
        currentUserService.requireAdmin(request);
        productService.deleteProduct(id);
        return ResponseEntity.noContent().build();
    }
}
