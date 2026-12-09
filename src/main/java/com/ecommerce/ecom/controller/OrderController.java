package com.ecommerce.ecom.controller;

import com.ecommerce.ecom.dto.OrderResponse;
import com.ecommerce.ecom.service.OrderService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService){
        this.orderService = orderService;
    }

    @PostMapping("/checkout")
    public OrderResponse checkout(Authentication auth){
        return orderService.checkout((auth.getName()));
    }

    @GetMapping
    public List<OrderResponse> getOrder(Authentication auth){
        return orderService.getOrders(auth.getName());
    }

    @GetMapping("/{id}")
    public OrderResponse getOrder(Authentication auth, @PathVariable Long id) {
        return orderService.getOrder(auth.getName(), id);
    }
}
