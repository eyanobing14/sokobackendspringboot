package com.eyano.sokobackendspringboot.repositories;

import com.eyano.sokobackendspringboot.entities.Product;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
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

    @Modifying
    @Query("UPDATE Product p SET p.categoryType = null WHERE p.categoryType.id = :categoryTypeId")
    void setCategoryTypeToNullByCategoryTypeId(@Param("categoryTypeId") UUID categoryTypeId);

    @Query("SELECT p FROM Product p WHERE LOWER(p.name) LIKE LOWER(CONCAT('%', :query, '%')) OR LOWER(p.description) LIKE LOWER(CONCAT('%', :query, '%')) OR LOWER(p.brand) LIKE LOWER(CONCAT('%', :query, '%'))")
    List<Product> search(@Param("query") String query);
}
