package com.ecommerce.ecom.controller;


import com.ecommerce.ecom.dto.CartItemRequest;
import com.ecommerce.ecom.dto.CartResponse;
import com.ecommerce.ecom.service.CartService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService){
        this.cartService = cartService;
    }
    @GetMapping
    public CartResponse getCart(Authentication auth) {
        return cartService.getCart(auth.getName());

    }
    @PostMapping("/items")
    public CartResponse addItem (Authentication auth, @Valid @RequestBody CartItemRequest request){
        return cartService.addItem(auth.getName(), request);

    }

    @PutMapping("/items")
    public CartResponse updateItem(Authentication auth,
                                   @Valid @RequestBody CartItemRequest request) {
        return cartService.updateItem(auth.getName(), request);
    }

    @DeleteMapping("/items/{productId}")
    public CartResponse removeItem(Authentication auth, @PathVariable Long productId) {
        return cartService.removeItem(auth.getName(), productId);
    }

    @DeleteMapping
    public CartResponse clearCart(Authentication auth) {
        return cartService.clearCart(auth.getName());
    }
}
