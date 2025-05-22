package com.eyano.sokobackendspringboot.mapper;

import com.eyano.sokobackendspringboot.dto.ProductDto;
import com.eyano.sokobackendspringboot.dto.ProductResourceDto;
import com.eyano.sokobackendspringboot.dto.ProductVariantDto;
import com.eyano.sokobackendspringboot.entities.*;
import com.eyano.sokobackendspringboot.services.CategoryService;
import com.eyano.sokobackendspringboot.repositories.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
public class ProductMapper {
    @Autowired
    private CategoryService categoryService;

    @Autowired
    private ProductRepository productRepository; // Ajout pour vérifier l'unicité du slug

    public Product mapToProductEntity(ProductDto productDto) {
        Product product = new Product();
        product.setName(productDto.getName());
        product.setDescription(productDto.getDescription());
        product.setBrand(productDto.getBrand());
        product.setRating(productDto.getRating());
        product.setNewArrival(productDto.isNewArrival());
        product.setPrice(productDto.getPrice());

        // Gérer le slug
        String slug = productDto.getSlug();
        if (slug == null || slug.isBlank()) {
            slug = generateSlug(productDto.getName());
        }
        // Vérifier l'unicité du slug
        String originalSlug = slug;
        int suffix = 1;
        while (productRepository.findBySlug(slug) != null) {
            slug = originalSlug + "-" + suffix++;
        }
        product.setSlug(slug);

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

    public ProductDto mapToProductDto(Product product) {
        ProductDto productDto = new ProductDto();
        productDto.setId(product.getId());
        productDto.setName(product.getName());
        productDto.setDescription(product.getDescription());
        productDto.setBrand(product.getBrand());
        productDto.setRating(product.getRating());
        productDto.setNewArrival(product.isNewArrival());
        productDto.setPrice(product.getPrice());
        productDto.setCategoryId(product.getCategory() != null ? product.getCategory().getId() : null);
        productDto.setCategoryName(product.getCategory() != null ? product.getCategory().getName() : null);
        productDto.setCategoryTypeId(product.getCategoryType() != null ? product.getCategoryType().getId() : null);
        productDto.setCategoryTypeName(product.getCategoryType() != null ? product.getCategoryType().getName() : null);

        if (product.getProductVariants() != null) {
            productDto.setVariants(product.getProductVariants().stream()
                    .map(this::mapToProductVariantDto)
                    .collect(Collectors.toList()));
        }

        if (product.getResources() != null) {
            productDto.setProductResources(product.getResources().stream()
                    .map(this::mapToProductResourceDto)
                    .collect(Collectors.toList()));
            productDto.setThumbnail(getProductThumbnail(product.getResources()));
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

    public List<ProductDto> getProductsDto(List<Product> products) {
        return products.stream().map(this::mapToProductDto).toList();
    }

    private String getProductThumbnail(List<Resources> resources) {
        if (resources == null || resources.isEmpty()) {
            return null;
        }
        return resources.stream()
                .filter(Resources::getIsPrimary)
                .map(Resources::getUrl)
                .findFirst()
                .orElse(null);
    }

    public List<ProductVariantDto> mapProductVariantListToDto(List<ProductVariant> productVariants) {
        return productVariants.stream().map(this::mapToProductVariantDto).toList();
    }

    public List<ProductResourceDto> mapProductResourcesListToDto(List<Resources> resources) {
        return resources.stream().map(this::mapToProductResourceDto).toList();
    }

    // Méthode pour générer un slug à partir du nom du produit
    private String generateSlug(String name) {
        if (name == null || name.isBlank()) {
            return UUID.randomUUID().toString(); // Fallback à UUID si le nom est vide
        }
        return name.toLowerCase()
                .replaceAll("[^a-z0-9]+", "-") // Remplacer les caractères non alphanumériques par des tirets
                .replaceAll("^-|-$", ""); // Supprimer les tirets en début ou fin
    }
}