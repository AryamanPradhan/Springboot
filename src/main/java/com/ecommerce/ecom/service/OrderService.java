package com.ecommerce.ecom.service;

import com.ecommerce.ecom.dto.OrderItemResponse;
import com.ecommerce.ecom.dto.OrderResponse;
import com.ecommerce.ecom.entity.Cart;
import com.ecommerce.ecom.entity.Order;
import com.ecommerce.ecom.entity.OrderItem;
import com.ecommerce.ecom.entity.Product;
import com.ecommerce.ecom.exception.ResourceNotFoundException;
import com.ecommerce.ecom.repository.CartRepository;
import com.ecommerce.ecom.repository.OrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

import static org.apache.logging.log4j.ThreadContext.isEmpty;

@Service
public class OrderService {

private  final OrderRepository orderRepository;
private  final CartRepository cartRepository;

public  OrderService (OrderRepository orderRepository, CartRepository cartRepository){
    this.cartRepository = cartRepository;
    this.orderRepository = orderRepository;
}

@Transactional
public OrderResponse checkout(String email){
    Cart cart = cartRepository.findByUserEmail(email)
            .orElseThrow(()-> new ResourceNotFoundException("Cart not found"));

    if (cart.getItems().isEmpty()){
        throw new IllegalArgumentException("Cart is empty");
    }

    Order order = new Order();
    order.setUser(cart.getUser());
    BigDecimal total = BigDecimal.ZERO;

    for (var cartItem : cart.getItems()) {
        Product product = cartItem.getProduct();
        if(product.getStock() < cartItem.getQuantity()) {
            throw new IllegalArgumentException("Not enough stock for " + product.getName());
        }
        product.setStock(product.getStock() - cartItem.getQuantity());

        OrderItem orderItem = new OrderItem();
        orderItem.setOrder(order);
        orderItem.setProduct(product);
        orderItem.setQuantity(cartItem.getQuantity());
        orderItem.setPriceAtPurchase(product.getPrice());
        order.getItems().add(orderItem);

        total = total.add(product.getPrice().multiply(BigDecimal.valueOf(cartItem.getQuantity())));

    }

    order.setTotal(total);
    Order saved = orderRepository.save(order);
    cart.getItems().clear();
    return toResponse(saved);
}

@Transactional(readOnly = true)
public List<OrderResponse> getOrders(String email){
    return orderRepository.findByUserEmailOrderByCreatedAtDesc(email)
            .stream().map(this::toResponse).toList();
}

@Transactional(readOnly = true)
    public OrderResponse getOrder(String email, Long id){
    return  orderRepository.findByIdAndUserEmail(id,email)
            .map(this::toResponse)
            .orElseThrow(()-> new ResourceNotFoundException("Order not found"));
    }

private OrderResponse toResponse(Order order){
    List<OrderItemResponse> items = order.getItems().stream()
            .map(i -> new OrderItemResponse(
                    i.getProduct().getId(),
                    i.getProduct().getName(),
                    i.getQuantity(),
                    i.getPriceAtPurchase(),
                    i.getPriceAtPurchase().multiply(BigDecimal.valueOf(i.getQuantity()))))
            .toList();

        return new OrderResponse(order.getId(), order.getStatus().name(),
                order.getTotal(),order.getCreatedAt(), items);

}



}
