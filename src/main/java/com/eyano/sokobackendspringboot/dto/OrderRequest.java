package com.eyano.sokobackendspringboot.dto;

import com.eyano.sokobackendspringboot.entities.Product;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


import java.util.Date;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderRequest {


    private UUID userId;
    private Date orderDate;

    private UUID addressId;

    private List<OrderItemRequest> orderItemRequests;

    private Double totalAmount;
    private Double discount;

    private String paymentMethod;

    private Date expectedDeliveryDate;

    public List<UUID> getItemIds() {
        return orderItemRequests.stream()
                .map(OrderItemRequest::getProductId)
                .collect(Collectors.toList());
    }
}