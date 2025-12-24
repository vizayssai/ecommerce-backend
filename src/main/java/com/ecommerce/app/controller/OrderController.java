package com.ecommerce.app.controller;

import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.ecommerce.app.entity.Order;
import com.ecommerce.app.entity.User;
import com.ecommerce.app.repository.UserRepository;
import com.ecommerce.app.service.OrderService;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;
    private final UserRepository userRepository;

    public OrderController(OrderService orderService, UserRepository userRepository) {
        this.orderService = orderService;
        this.userRepository = userRepository;
    }

    // ✅ PLACE ORDER (ONLINE / COD)
    // example:
    // POST /api/orders/place?paymentMode=COD
    // POST /api/orders/place?paymentMode=ONLINE
    @PostMapping("/place")
    public Order placeOrder(
            @RequestParam String paymentMode,
            Authentication authentication) {

        String email = authentication.getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return orderService.placeOrder(user.getId(), paymentMode);
    }

    // ✅ GET MY ORDERS (JWT)
    @GetMapping
    public List<Order> getMyOrders(Authentication authentication) {

        String email = authentication.getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return orderService.getOrdersByUser(user.getId());
    }

    // ✅ CANCEL ORDER
    // PUT /api/orders/{orderId}/cancel
    @PutMapping("/{orderId}/cancel")
    public void cancelOrder(@PathVariable Long orderId) {
        orderService.cancelOrder(orderId);
    }

    // ✅ REPLACE ORDER
    // PUT /api/orders/{orderId}/replace
    @PutMapping("/{orderId}/replace")
    public void replaceOrder(@PathVariable Long orderId) {
        orderService.replaceOrder(orderId);
    }
}
