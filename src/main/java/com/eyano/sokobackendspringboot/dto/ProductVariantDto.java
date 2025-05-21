package com.eyano.sokobackendspringboot.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductVariantDto {
    private UUID id;
    @NotNull
    private String color;
    @NotNull
    private String size;
    @NotNull
    private Integer stockQuantity;
}