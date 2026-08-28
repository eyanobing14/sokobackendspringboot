package com.eyano.sokobackendspringboot.dto;

import com.eyano.sokobackendspringboot.entities.CartItem;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CartResponse {

    private UUID id;
    private List<CartItem> items;
    private double totalAmount;
    private int itemCount;
}
