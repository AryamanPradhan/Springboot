package com.ecommerce.ecom.controller;

import com.ecommerce.ecom.dto.OrderResponse;
import com.ecommerce.ecom.dto.StatusUpdateRequest;
import com.ecommerce.ecom.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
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
    public List<OrderResponse> getOrders(Authentication auth,
                                         @RequestParam(required = false) String status) {
        return orderService.getOrders(auth.getName(), status);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}/status")
    public OrderResponse updateStatus(@PathVariable Long id,
                                      @Valid @RequestBody StatusUpdateRequest request) {
        return orderService.updateStatus(id, request.status());
    }

    @GetMapping("/{id}")
    public OrderResponse getOrder(Authentication auth, @PathVariable Long id) {
        return orderService.getOrder(auth.getName(), id);
    }
}
