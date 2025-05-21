package com.eyano.sokobackendspringboot.controllers;

import com.eyano.sokobackendspringboot.dto.ProductDto;
import com.eyano.sokobackendspringboot.entities.Product;
import com.eyano.sokobackendspringboot.services.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;

@RestController
@RequestMapping ("/api/products")
public class ProductController {
    private ProductService productService;

    @Autowired
    public ProductController (ProductService productService){
        this.productService=productService;
    }

    @GetMapping
    public List<Product> getAllProducts(){
        List<Product> productList= productService.getAllProducts();
        return new ResponseEntity<>(productList, HttpStatus.OK).getBody();
    }
    //Create product
    @PostMapping
    public ResponseEntity<Product> createProduct(@RequestBody ProductDto productDto){
        Product product=productService.addProduct(productDto);
        return new ResponseEntity<>(product,HttpStatus.CREATED);
    }
}
