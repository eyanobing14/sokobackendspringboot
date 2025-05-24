package com.eyano.sokobackendspringboot.auth.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthorityDto {
    private UUID id;
    private String roleCode;
    private String roleDescription;
    private String authority; // Added to match desired JSON
}