package com.ecommerce.app.repository;

import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import com.ecommerce.app.entity.Cart;

public interface CartRepository extends JpaRepository<Cart, Long> {

    @Query("""
        SELECT c FROM Cart c
        LEFT JOIN FETCH c.items i
        LEFT JOIN FETCH i.product
        WHERE c.userId = :userId
    """)
    Cart findByUserIdWithItems(@Param("userId") Long userId);

    Cart findByUserId(Long userId);
}
