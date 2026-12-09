package com.ecommerce.ecom.dto;

import java.math.BigDecimal;

public record OrderItemResponse(
        Long id,
        String productName,
        int quantity,
        BigDecimal priceAtPurchase,
        BigDecimal subtotal
){}
