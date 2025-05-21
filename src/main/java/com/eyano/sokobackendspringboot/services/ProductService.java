package com.eyano.sokobackendspringboot.services;

import com.eyano.sokobackendspringboot.dto.ProductDto;
import com.eyano.sokobackendspringboot.entities.Product;

import java.util.List;
import java.util.UUID;

public interface ProductService {
    Product addProduct(ProductDto productDto);
    List<ProductDto> getAllProducts(UUID categoryId, UUID typeId); // Changé de List<Product> à List<ProductDto>
}