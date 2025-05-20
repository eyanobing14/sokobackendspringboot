package com.eyano.sokobackendspringboot.services;

import com.eyano.sokobackendspringboot.dto.ProductDto;
import com.eyano.sokobackendspringboot.entities.Product;

import java.util.List;


public interface ProductService {

    public Product addProduct(ProductDto product);
    public List<Product> getAllProducts();


}
