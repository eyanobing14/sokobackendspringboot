package com.eyano.sokobackendspringboot.repositories;

import com.eyano.sokobackendspringboot.entities.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface OrderItemRepository extends JpaRepository<OrderItem, UUID> {
    boolean existsByProductId(UUID productId);
}
