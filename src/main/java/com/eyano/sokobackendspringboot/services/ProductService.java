package com.eyano.sokobackendspringboot.services;

import com.eyano.sokobackendspringboot.dto.ProductDto;
import com.eyano.sokobackendspringboot.entities.Product;

import java.util.List;
import java.util.UUID;

public interface ProductService {
    Product addProduct(ProductDto productDto);
    List<ProductDto> getAllProducts(UUID categoryId, UUID typeId);
    ProductDto getProductBySlug(String slug);
    ProductDto getProductById(UUID id);
    Product updateProduct(ProductDto productDto);
    Product fetchProductById(UUID uuid) throws Exception;
    void deleteProduct(UUID id);
    ProductDto convertToDto(Product product);
}