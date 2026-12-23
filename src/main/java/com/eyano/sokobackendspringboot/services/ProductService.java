package com.eyano.sokobackendspringboot.services;

import com.eyano.sokobackendspringboot.dto.ProductDto;
import com.eyano.sokobackendspringboot.entities.Product;

import java.util.List;
import java.util.UUID;

public interface ProductService {

    Product addProduct(ProductDto product);

    List<Product> getAllProducts();

    List<Product> filterProducts(UUID categoryId, UUID typeId, String slug, String query);

    Product getProduct(String idOrSlug);

    Product updateProduct(UUID id, ProductDto productDto);

    void deleteProduct(UUID id);

    void recalculateRating(UUID productId);
}
