package com.eyano.sokobackendspringboot.repositories;

import com.eyano.sokobackendspringboot.entities.Product;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

public interface ProductRepository extends JpaRepository<Product, UUID>, JpaSpecificationExecutor<Product> {
    @Query("SELECT p FROM Product p JOIN FETCH p.productVariants WHERE p.id = :id")
    Optional<Product> findByIdWithVariants(@Param("id") UUID id);

    @Query("SELECT p FROM Product p JOIN FETCH p.resources WHERE p.id = :id")
    Optional<Product> findByIdWithResources(@Param("id") UUID id);

    @EntityGraph(attributePaths = {"category", "categoryType"})
    Optional<Product> findById(UUID id);

    @EntityGraph(attributePaths = {"category", "categoryType"})
    Product findBySlug(String slug);

    @Query("SELECT p.updatedAt FROM Product p WHERE p.id = :id")
    Optional<LocalDateTime> findUpdatedAtById(@Param("id") UUID id);
}