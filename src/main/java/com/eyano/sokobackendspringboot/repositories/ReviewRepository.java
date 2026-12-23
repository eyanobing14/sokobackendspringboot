package com.eyano.sokobackendspringboot.repositories;

import com.eyano.sokobackendspringboot.entities.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ReviewRepository extends JpaRepository<Review, UUID> {
    List<Review> findByProductIdOrderByCreatedAtDesc(UUID productId);
    Optional<Review> findByProductIdAndUserId(UUID productId, UUID userId);
    void deleteByProductId(UUID productId);
}
