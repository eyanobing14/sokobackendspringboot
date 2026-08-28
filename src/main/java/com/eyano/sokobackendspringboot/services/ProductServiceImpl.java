package com.eyano.sokobackendspringboot.services;

import com.eyano.sokobackendspringboot.dto.ProductDto;
import com.eyano.sokobackendspringboot.entities.Product;
import com.eyano.sokobackendspringboot.exceptions.ResourceNotFoundException;
import com.eyano.sokobackendspringboot.mapper.ProductMapper;
import com.eyano.sokobackendspringboot.repositories.ProductRepository;
import com.eyano.sokobackendspringboot.specification.ProductSpecification;
import org.apache.coyote.BadRequestException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class ProductServiceImpl implements ProductService {
    private static final Logger logger = LoggerFactory.getLogger(ProductServiceImpl.class);

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CategoryService categoryService;

    @Autowired
    private ProductMapper productMapper;

    @Override
    @Transactional
    public Product addProduct(ProductDto productDto) {
        Product product = productMapper.mapToProductEntity(productDto);
        return productRepository.save(product);
    }

    @Override
    public List<ProductDto> getAllProducts(UUID categoryId, UUID typeId) {
        Specification<Product> productSpecification = Specification.where(null);
        if (null != categoryId) {
            productSpecification = productSpecification.and(ProductSpecification.hasCategory(categoryId));
        }
        if (null != typeId) {
            productSpecification = productSpecification.and(ProductSpecification.hasCategoryTypeId(typeId));
        }
        List<Product> products = productRepository.findAll(productSpecification);
        return productMapper.getProductsDto(products);
    }

    @Override
    public ProductDto getProductBySlug(String slug) {
        Product product = productRepository.findBySlug(slug);
        if (null == product) {
            throw new ResourceNotFoundException("Product Not Found for slug: " + slug);
        }
        ProductDto productDto = productMapper.mapToProductDto(product);
        productDto.setCategoryId(product.getCategory().getId());
        productDto.setCategoryTypeId(product.getCategoryType().getId());
        productDto.setVariants(productMapper.mapProductVariantListToDto(product.getProductVariants()));
        productDto.setProductResources(productMapper.mapProductResourcesListToDto(product.getResources()));
        return productDto;
    }

    @Override
    public ProductDto getProductById(UUID id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product Not Found for ID: " + id));
        return productMapper.mapToProductDto(product);
    }

    @Override
    @Transactional
    public Product updateProduct(ProductDto productDto) {
        if (productDto.getId() == null && (productDto.getSlug() == null || productDto.getSlug().isBlank())) {
            logger.error("Product ID or slug is required for update");
            throw new IllegalArgumentException("Product ID or slug must be provided for update");
        }

        // Trouver le produit par ID ou slug
        Product existingProduct;
        UUID productId;
        String productSlug;
        if (productDto.getId() != null) {
            existingProduct = productRepository.findById(productDto.getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Product Not Found for ID: " + productDto.getId()));
            productId = productDto.getId();
            productSlug = existingProduct.getSlug();
        } else {
            existingProduct = productRepository.findBySlug(productDto.getSlug());
            if (existingProduct == null) {
                throw new ResourceNotFoundException("Product Not Found for slug: " + productDto.getSlug());
            }
            productId = existingProduct.getId();
            productSlug = productDto.getSlug();
        }

        logger.info("Updating product with ID: {}, slug: {}", productId, productSlug);

        // Vérification de concurrence
        LocalDateTime loadedUpdatedAt = existingProduct.getUpdatedAt();
        Optional<LocalDateTime> currentUpdatedAt = productRepository.findUpdatedAtById(productId);
        if (currentUpdatedAt.isEmpty() || !loadedUpdatedAt.equals(currentUpdatedAt.get())) {
            logger.warn("Concurrent modification detected for product ID: {}", productId);
            throw new RuntimeException("Concurrent modification detected: Product has been modified by another transaction");
        }

        // Mettre à jour les champs autorisés
        if (productDto.getName() != null && !productDto.getName().isBlank()) {
            existingProduct.setName(productDto.getName());
            // Régénérer le slug si le nom change
            String newSlug = productMapper.generateSlug(productDto.getName());
            if (!newSlug.equals(productSlug)) {
                String originalSlug = newSlug;
                int suffix = 1;
                while (productRepository.findBySlug(newSlug) != null && !newSlug.equals(productSlug)) {
                    newSlug = originalSlug + "-" + suffix++;
                }
                existingProduct.setSlug(newSlug);
            }
        }
        if (productDto.getPrice() != null) {
            existingProduct.setPrice(productDto.getPrice());
        }
        if (productDto.getBrand() != null && !productDto.getBrand().isBlank()) {
            existingProduct.setBrand(productDto.getBrand());
        }
        if (productDto.getRating() != null) {
            existingProduct.setRating(productDto.getRating());
        }
        if (productDto.getDescription() != null) {
            existingProduct.setDescription(productDto.getDescription());
        }

        // Sauvegarder le produit mis à jour
        Product savedProduct = productRepository.save(existingProduct);
        logger.info("Successfully updated product with ID: {}", savedProduct.getId());
        return savedProduct;
    }

    @Override
    public Product fetchProductById(UUID id) throws Exception {
        return productRepository.findById(id).orElseThrow(BadRequestException::new);
    }

    @Override
    @Transactional
    public void deleteProduct(UUID id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product Not Found for ID: " + id));
        productRepository.deleteById(id);
    }

    @Override
    public ProductDto convertToDto(Product product) {
        ProductDto productDto = productMapper.mapToProductDto(product);
        if (product.getCategory() != null) {
            productDto.setCategoryId(product.getCategory().getId());
        }
        if (product.getCategoryType() != null) {
            productDto.setCategoryTypeId(product.getCategoryType().getId());
        }
        productDto.setVariants(productMapper.mapProductVariantListToDto(product.getProductVariants()));
        productDto.setProductResources(productMapper.mapProductResourcesListToDto(product.getResources()));
        return productDto;
    }
}