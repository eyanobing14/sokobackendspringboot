package com.eyano.sokobackendspringboot.repositories;

import com.eyano.sokobackendspringboot.entities.CartItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface CartItemRepository extends JpaRepository<CartItem, UUID> {
    List<CartItem> findByUserId(UUID userId);
    Optional<CartItem> findByUserIdAndVariantId(UUID userId, UUID variantId);
    void deleteByUserIdAndVariantId(UUID userId, UUID variantId);
    void deleteByUserId(UUID userId);
    void deleteByProductId(UUID productId);
}
