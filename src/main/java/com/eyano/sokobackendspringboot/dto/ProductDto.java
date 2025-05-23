package com.eyano.sokobackendspringboot.dto;

import jakarta.validation.constraints.NotBlank;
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
public class ProductDto {

    private UUID id;

    @NotBlank(message = "Le nom du produit ne peut pas être vide")
    private String name;

    private String description;

    @NotNull(message = "Le prix ne peut pas être nul")
    private BigDecimal price;

    @NotBlank(message = "La marque ne peut pas être vide")
    private String brand;

    private Float rating;

    private boolean isNewArrival;

    @NotNull(message = "L'ID de catégorie ne peut pas être nul")
    private UUID categoryId;

    private UUID categoryTypeId;

    private String categoryName;

    private String categoryTypeName;

    private List<ProductVariantDto> variants;

    private List<ProductResourceDto> productResources;

    private String thumbnail;

    private String slug;
}