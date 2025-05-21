package com.eyano.sokobackendspringboot.services;

import com.eyano.sokobackendspringboot.dto.ProductDto;
import com.eyano.sokobackendspringboot.dto.ProductResourceDto;
import com.eyano.sokobackendspringboot.dto.ProductVariantDto;
import com.eyano.sokobackendspringboot.mapper.ProductMapper;
import com.eyano.sokobackendspringboot.repositories.ProductRepository;
import com.eyano.sokobackendspringboot.entities.*;
import com.eyano.sokobackendspringboot.specification.ProductSpecification;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class ProductServiceImpl implements ProductService {
    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CategoryService categoryService;
    @Autowired
    private ProductMapper productMapper;

    @Override
    public Product addProduct(ProductDto productDto) {
        Product product = productMapper.mapToProductEntity(productDto);
        return productRepository.save(product);
    }

    @Override
    public List<ProductDto> getAllProducts(UUID categoryId, UUID typeId) {
        Specification<Product> productSpecification=Specification.where(null);
        if(null!=categoryId){
            productSpecification=   productSpecification.and(ProductSpecification.hasCategory((categoryId)));
        }
        if (null != typeId){
            productSpecification=   productSpecification.and(ProductSpecification.hasCategoryTypeId((typeId)));
        }
        List<Product> products = productRepository.findAll(productSpecification);
        return productMapper.getProductsDto(products);
    }


}