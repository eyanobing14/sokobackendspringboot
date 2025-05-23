package com.eyano.sokobackendspringboot.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductResourceDto {
    private UUID id;

    @NotBlank(message = "Le nom de la ressource ne peut pas être vide")
    private String name;

    @NotBlank(message = "L'URL de la ressource ne peut pas être vide")
    private String url;

    @NotBlank(message = "Le type de la ressource ne peut pas être vide")
    private String type;

    private Long version;

    private Boolean isPrimary;
}