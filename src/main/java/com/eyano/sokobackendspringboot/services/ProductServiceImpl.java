package com.eyano.sokobackendspringboot.services;

import com.eyano.sokobackendspringboot.dto.ProductDto;
import com.eyano.sokobackendspringboot.repositories.CategoryRepository;
import com.eyano.sokobackendspringboot.repositories.ProductRepository;
import jakarta.validation.constraints.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.eyano.sokobackendspringboot.entities.*;

import java.util.List;
import java.util.UUID;

@Service
public class ProductServiceImpl implements ProductService {
    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CategoryService categoryService;

    @Override
    public Product addProduct(ProductDto productDto) {
        Product product = mapToProductEntity(productDto);
        return productRepository.save(product);
    }

    @Override
    public List<Product> getAllProducts() {
        List<Product> products= productRepository.findAll();
        //To do Mapping of products into productDto
        return products;
    }

    private Product mapToProductEntity(ProductDto productDto){
        Product product= new Product();
        product.setName(productDto.getName());
        product.setDescription(productDto.getDescription());
        product.setBrand(productDto.getBrand());
        product.setNewArrival(productDto.isNewArrival());
        product.setPrice(productDto.getPrice());

        Category category=categoryService.getCategory(productDto.getCategoryId());
        if (null != category){
            product.setCategory((category));
            UUID categoryTypeId =productDto.getCategoryTypeId();
            CategoryType categoryType= category.getCategoryTypes().stream().filter(categoryType1 -> categoryType1.getId().equals(categoryTypeId)).findFirst().orElse(null);
            product.setCategoryType(categoryType);
        }

        return product;
    }


}