package com.eyano.sokobackendspringboot.services;


import com.eyano.sokobackendspringboot.dto.ProductDto;
import com.eyano.sokobackendspringboot.repositories.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.eyano.sokobackendspringboot.entities.*;

import java.util.List;

@Service
public class ProductServiceImpl implements ProductService {
    @Autowired
    private ProductRepository productRepository;

    @Override
    public Product addProduct(ProductDto product) {

        return null;
    }

    @Override
    public List<Product> getAllProducts() {
        List<Product> products= productRepository.findAll();
        //To do Mapping of products into productDto
        return products;
    }

    private Product creteproduct(ProductDto productDto){
        Product product= new Product();
        product.setName(productDto.getName());
        product.setDescription(productDto.getDescription());
        product.setBrand(productDto.getBrand());
        product.setNewArrival(productDto.isNewArrival());
        product.setPrice(productDto.getPrice());

        return product;
    }
}
