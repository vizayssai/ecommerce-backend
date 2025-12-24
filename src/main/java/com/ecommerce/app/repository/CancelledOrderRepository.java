package com.ecommerce.app.repository;

import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import jakarta.transaction.Transactional;

@Repository
public interface CancelledOrderRepository {

    @Modifying
    @Transactional
    @Query(value = """
        INSERT INTO cancelled_orders (order_id, user_id, order_date, total_amount, cancelled_at)
        SELECT id, user_id, order_date, total_amount, NOW()
        FROM orders
        WHERE id = :orderId
        """, nativeQuery = true)
    void archiveCancelledOrder(@Param("orderId") Long orderId);

}



