package com.eyano.sokobackendspringboot.repositories;

import com.eyano.sokobackendspringboot.entities.Product;
import com.eyano.sokobackendspringboot.entities.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ReviewRepository extends JpaRepository<Review, UUID> {
    List<Review> findByProductOrderByCreatedAtDesc(Product product);
    
    @Query("SELECT AVG(r.rating) FROM Review r WHERE r.product.id = :productId")
    Double getAverageRating(@Param("productId") UUID productId);
    
    @Query("SELECT COUNT(r) FROM Review r WHERE r.product.id = :productId")
    Long getReviewCount(@Param("productId") UUID productId);
    
    boolean existsByUserIdAndProductId(UUID userId, UUID productId);
}
