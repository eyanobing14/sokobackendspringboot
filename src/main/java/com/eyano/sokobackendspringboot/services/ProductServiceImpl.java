package com.eyano.sokobackendspringboot.services;

import com.eyano.sokobackendspringboot.dto.ProductDto;
import com.eyano.sokobackendspringboot.dto.ProductResourceDto;
import com.eyano.sokobackendspringboot.dto.ProductVariantDto;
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

    @Override
    public Product addProduct(ProductDto productDto) {
        Product product = mapToProductEntity(productDto);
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
        return products.stream()
                .map(this::mapToProductDto)
                .collect(Collectors.toList());
    }

    private Product mapToProductEntity(ProductDto productDto) {
        Product product = new Product();
        product.setName(productDto.getName());
        product.setDescription(productDto.getDescription());
        product.setBrand(productDto.getBrand());
        product.setRating(productDto.getRating());
        product.setNewArrival(productDto.isNewArrival());
        product.setPrice(productDto.getPrice());

        Category category = categoryService.getCategory(productDto.getCategoryId());
        if (null != category) {
            product.setCategory(category);
            UUID categoryTypeId = productDto.getCategoryTypeId();

            CategoryType categoryType = category.getCategoryTypes().stream()
                    .filter(categoryType1 -> categoryType1.getId().equals(categoryTypeId))
                    .findFirst()
                    .orElse(null);
            product.setCategoryType(categoryType);
        }

        if (null != productDto.getVariants()) {
            product.setProductVariants(mapToProductVariant(productDto.getVariants(), product));
        }
        if (null != productDto.getProductResources()) {
            product.setResources(mapToProductResources(productDto.getProductResources(), product));
        }

        return product;
    }

    private List<Resources> mapToProductResources(List<ProductResourceDto> productResources, Product product) {
        return productResources.stream().map(productResourceDto -> {
            Resources resources = new Resources();
            resources.setName(productResourceDto.getName());
            resources.setType(productResourceDto.getType());
            resources.setUrl(productResourceDto.getUrl());
            resources.setIsPrimary(productResourceDto.getIsPrimary());
            resources.setProduct(product);
            return resources;
        }).collect(Collectors.toList());
    }

    private List<ProductVariant> mapToProductVariant(List<ProductVariantDto> productVariantDtos, Product product) {
        return productVariantDtos.stream().map(productVariantDto -> {
            ProductVariant productVariant = new ProductVariant();
            productVariant.setColor(productVariantDto.getColor());
            productVariant.setSize(productVariantDto.getSize());
            productVariant.setStockQuantity(productVariantDto.getStockQuantity());
            productVariant.setProduct(product);
            return productVariant;
        }).collect(Collectors.toList());
    }

    private ProductDto mapToProductDto(Product product) {
        ProductDto productDto = new ProductDto();
        productDto.setId(product.getId());
        productDto.setName(product.getName());
        productDto.setDescription(product.getDescription());
        productDto.setBrand(product.getBrand());
        productDto.setRating(product.getRating());
        productDto.setNewArrival(product.isNewArrival());
        productDto.setPrice(product.getPrice());
        productDto.setCategoryId(product.getCategory() != null ? product.getCategory().getId() : null);
        productDto.setCategoryTypeId(product.getCategoryType() != null ? product.getCategoryType().getId() : null);

        if (product.getProductVariants() != null) {
            productDto.setVariants(product.getProductVariants().stream()
                    .map(this::mapToProductVariantDto)
                    .collect(Collectors.toList()));
        }

        if (product.getResources() != null) {
            productDto.setProductResources(product.getResources().stream()
                    .map(this::mapToProductResourceDto)
                    .collect(Collectors.toList()));
        }

        return productDto;
    }

    private ProductVariantDto mapToProductVariantDto(ProductVariant productVariant) {
        ProductVariantDto variantDto = new ProductVariantDto();
        variantDto.setId(productVariant.getId());
        variantDto.setColor(productVariant.getColor());
        variantDto.setSize(productVariant.getSize());
        variantDto.setStockQuantity(productVariant.getStockQuantity());
        return variantDto;
    }

    private ProductResourceDto mapToProductResourceDto(Resources resource) {
        ProductResourceDto resourceDto = new ProductResourceDto();
        resourceDto.setName(resource.getName());
        resourceDto.setType(resource.getType());
        resourceDto.setUrl(resource.getUrl());
        resourceDto.setIsPrimary(resource.getIsPrimary());
        return resourceDto;
    }
}