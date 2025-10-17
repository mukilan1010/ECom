package com.mukil.Ecom.model.dto;

public record OrderItemRequest(
        int productId,
        int quantity
) {
}
