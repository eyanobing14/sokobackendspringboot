package com.eyano.sokobackendspringboot.dto;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@NotNull
public class ProductDto {

    private UUID id;
    private String name;
    private String description;
    private BigDecimal price;
    private String brand;
    private Float rating;
    private boolean isNewArrival;
    private UUID categoryId;
    private UUID categoryTypeId;
    private String categoryName; // Ajout du champ categoryName
    private String categoryTypeName; // Ajout du champ categoryTypeName
    private List<ProductVariantDto> variants;
    private List<ProductResourceDto> productResources;
    private String thumbnail;
    private String slug;
}