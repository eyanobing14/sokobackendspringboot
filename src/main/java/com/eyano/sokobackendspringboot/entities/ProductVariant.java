package com.eyano.sokobackendspringboot.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "product_variant")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductVariant {

    @Id
    @GeneratedValue
    private UUID id;

    @Column(nullable = false)
    private String color;

    @Column
    private String size;

    @Column(nullable = false)
    private Integer stockQuantity;

    @Column
    private BigDecimal price;

    @JsonIgnore
    @ManyToOne
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    public Integer getStock() {
        return stockQuantity;
    }

    public BigDecimal getPrice() {
        if (price != null) {
            return price;
        }
        if (product != null && product.getPrice() != null) {
            return product.getPrice();
        }
        return BigDecimal.ZERO;
    }
}
