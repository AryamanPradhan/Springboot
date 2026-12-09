package com.ecommerce.ecom.repository;

import com.ecommerce.ecom.entity.CartItems;
import org.hibernate.internal.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CartItemRepository extends JpaRepository<CartItems, Long> {
    Optional<CartItems> findByCartIdAndProductId(Long cartId, Long productId);
}
