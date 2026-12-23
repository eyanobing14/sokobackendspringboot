package com.eyano.sokobackendspringboot.services;

import com.eyano.sokobackendspringboot.dto.ProductDto;
import com.eyano.sokobackendspringboot.dto.ProductResourceDto;
import com.eyano.sokobackendspringboot.dto.ProductVariantDto;
import com.eyano.sokobackendspringboot.entities.*;
import com.eyano.sokobackendspringboot.repositories.CartItemRepository;
import com.eyano.sokobackendspringboot.repositories.OrderItemRepository;
import com.eyano.sokobackendspringboot.repositories.ProductRepository;
import com.eyano.sokobackendspringboot.repositories.ReviewRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
public class ProductServiceImpl implements ProductService {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CategoryService categoryService;

    @Autowired
    private ReviewRepository reviewRepository;

    @Autowired
    private CartItemRepository cartItemRepository;

    @Autowired
    private OrderItemRepository orderItemRepository;

    @Override
    public Product addProduct(ProductDto productDto) {
        Product product = mapToProductEntity(productDto);
        return productRepository.save(product);
    }

    @Override
    @Transactional
    public Product updateProduct(UUID id, ProductDto productDto) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Produit introuvable"));
        if (productDto.getName() != null) {
            product.setName(productDto.getName());
            product.setSlug(productDto.getName().toLowerCase(Locale.ROOT)
                    .replaceAll("[^a-z0-9]+", "-")
                    .replaceAll("(^-|-$)", ""));
        }
        if (productDto.getDescription() != null) {
            product.setDescription(productDto.getDescription());
        }
        if (productDto.getPrice() != null) {
            product.setPrice(productDto.getPrice());
        }
        if (productDto.getBrand() != null) {
            product.setBrand(productDto.getBrand());
        }
        product.setNewArrival(productDto.isNewArrival());
        if (productDto.getCategoryId() != null) {
            Category category = categoryService.getCategory(productDto.getCategoryId());
            product.setCategory(category);
            if (productDto.getCategoryTypeId() != null && category.getCategoryTypes() != null) {
                CategoryType categoryType = category.getCategoryTypes().stream()
                        .filter(ct -> ct.getId().equals(productDto.getCategoryTypeId()))
                        .findFirst()
                        .orElse(null);
                product.setCategoryType(categoryType);
            }
        }
        return productRepository.save(product);
    }

    @Override
    @Transactional
    public void deleteProduct(UUID id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Produit introuvable"));
        if (orderItemRepository.existsByProductId(id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Produit présent dans des commandes, suppression impossible");
        }
        cartItemRepository.deleteByProductId(id);
        reviewRepository.deleteByProductId(id);
        productRepository.delete(product);
    }

    @Override
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    @Override
    public List<Product> filterProducts(UUID categoryId, UUID typeId, String slug, String query) {
        String normalizedQuery = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        String normalizedSlug = slug == null ? "" : slug.trim().toLowerCase(Locale.ROOT);

        return productRepository.findAll().stream()
                .filter(p -> categoryId == null || (p.getCategory() != null && categoryId.equals(p.getCategory().getId())))
                .filter(p -> typeId == null || (p.getCategoryType() != null && typeId.equals(p.getCategoryType().getId())))
                .filter(p -> normalizedSlug.isEmpty() || normalizedSlug.equalsIgnoreCase(p.getSlug()))
                .filter(p -> normalizedQuery.isEmpty() || matchesQuery(p, normalizedQuery))
                .toList();
    }

    @Override
    public Product getProduct(String idOrSlug) {
        try {
            UUID id = UUID.fromString(idOrSlug);
            return productRepository.findById(id)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Produit introuvable"));
        } catch (IllegalArgumentException ignored) {
            return productRepository.findAll().stream()
                    .filter(p -> idOrSlug.equalsIgnoreCase(p.getSlug()))
                    .findFirst()
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Produit introuvable"));
        }
    }

    @Override
    public void recalculateRating(UUID productId) {
        Product product = productRepository.findById(productId).orElse(null);
        if (product == null) {
            return;
        }
        List<Review> reviews = reviewRepository.findByProductIdOrderByCreatedAtDesc(productId);
        double average = reviews.stream().mapToInt(Review::getRating).average().orElse(0.0);
        product.setRating(average);
        productRepository.save(product);
    }

    private boolean matchesQuery(Product product, String query) {
        return contains(product.getName(), query)
                || contains(product.getDescription(), query)
                || contains(product.getBrand(), query);
    }

    private boolean contains(String value, String query) {
        return value != null && value.toLowerCase(Locale.ROOT).contains(query);
    }

    private Product mapToProductEntity(ProductDto productDto) {
        Product product = new Product();
        product.setName(productDto.getName());
        product.setDescription(productDto.getDescription());
        product.setBrand(productDto.getBrand());
        product.setNewArrival(productDto.isNewArrival());
        product.setPrice(productDto.getPrice());
        product.setRating(0.0);
        if (productDto.getName() != null) {
            product.setSlug(productDto.getName().toLowerCase()
                    .replaceAll("[^a-z0-9]+", "-")
                    .replaceAll("(^-|-$)", ""));
        }

        Category category = categoryService.getCategory(productDto.getCategoryId());
        if (category != null) {
            product.setCategory(category);
            UUID categoryTypeId = productDto.getCategoryTypeId();
            if (categoryTypeId != null && category.getCategoryTypes() != null) {
                CategoryType categoryType = category.getCategoryTypes().stream()
                        .filter(ct -> ct.getId().equals(categoryTypeId))
                        .findFirst()
                        .orElse(null);
                product.setCategoryType(categoryType);
            }
        }

        List<ProductVariant> variants = new ArrayList<>();
        if (productDto.getVariants() != null) {
            for (ProductVariantDto variantDto : productDto.getVariants()) {
                ProductVariant variant = ProductVariant.builder()
                        .color(variantDto.getColor())
                        .size(variantDto.getSize())
                        .stockQuantity(variantDto.getStockQuantity() != null ? variantDto.getStockQuantity() : 0)
                        .price(variantDto.getPrice())
                        .product(product)
                        .build();
                variants.add(variant);
            }
        }
        product.setProductVariants(variants);

        List<Resources> resources = new ArrayList<>();
        if (productDto.getProductResources() != null) {
            for (ProductResourceDto resourceDto : productDto.getProductResources()) {
                Resources resource = Resources.builder()
                        .name(resourceDto.getName())
                        .url(resourceDto.getUrl())
                        .isPrimary(resourceDto.getIsPrimary() != null ? resourceDto.getIsPrimary() : false)
                        .type(resourceDto.getType())
                        .product(product)
                        .build();
                resources.add(resource);
            }
        }
        product.setResources(resources);

        return product;
    }
}
