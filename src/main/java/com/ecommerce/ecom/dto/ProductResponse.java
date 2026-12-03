package com.ecommerce.ecom.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
public class ProductResponse {

    private Long id;
    private  String name;
    private BigDecimal price;
    private  int stock;

}
