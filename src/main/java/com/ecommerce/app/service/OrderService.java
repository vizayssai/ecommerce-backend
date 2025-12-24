package com.ecommerce.app.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ecommerce.app.entity.Cart;
import com.ecommerce.app.entity.CartItem;
import com.ecommerce.app.entity.Order;
import com.ecommerce.app.entity.OrderItem;
import com.ecommerce.app.entity.Product;
import com.ecommerce.app.exception.CartEmptyException;
import com.ecommerce.app.exception.InsufficientStockException;
import com.ecommerce.app.repository.CartItemRepository;
import com.ecommerce.app.repository.CartRepository;
import com.ecommerce.app.repository.OrderRepository;
import com.ecommerce.app.repository.ProductRepository;

@Service
public class OrderService {

    private final CartRepository cartRepository;
    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final CartItemRepository cartItemRepository;

    public OrderService(
            CartRepository cartRepository,
            OrderRepository orderRepository,
            ProductRepository productRepository,
            CartItemRepository cartItemRepository) {

        this.cartRepository = cartRepository;
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
        this.cartItemRepository = cartItemRepository;
    }

    // ✅ PLACE ORDER (ONLINE + COD)
    @Transactional
    public Order placeOrder(Long userId, String paymentMode) {

        Cart cart = cartRepository.findByUserIdWithItems(userId);

        if (cart == null || cart.getItems().isEmpty()) {
            throw new CartEmptyException("Cart is empty");
        }

        Order order = new Order();
        order.setUserId(userId);
        order.setOrderDate(LocalDateTime.now());
        order.setStatus("PLACED");

        // 💳 PAYMENT LOGIC
        order.setPaymentMode(paymentMode);

        if ("COD".equalsIgnoreCase(paymentMode)) {
            order.setPaymentStatus("PENDING");
        } else {
            order.setPaymentStatus("PAID"); // online payment success (mock)
        }

        double totalAmount = 0;
        List<OrderItem> orderItems = new ArrayList<>();

        for (CartItem cartItem : cart.getItems()) {

            Product product = cartItem.getProduct();

            if (product.getQuantity() < cartItem.getQuantity()) {
                throw new InsufficientStockException(
                        "Insufficient stock for " + product.getName());
            }

            product.setQuantity(product.getQuantity() - cartItem.getQuantity());
            productRepository.save(product);

            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setProduct(product);
            orderItem.setQuantity(cartItem.getQuantity());
            orderItem.setPrice(product.getPrice());

            totalAmount += product.getPrice() * cartItem.getQuantity();
            orderItems.add(orderItem);
        }

        order.setItems(orderItems);
        order.setTotalAmount(totalAmount);

        Order savedOrder = orderRepository.save(order);

        cartItemRepository.deleteByCartId(cart.getId());

        return savedOrder;
    }

    // ✅ GET ORDERS FOR LOGGED-IN USER
    public List<Order> getOrdersByUser(Long userId) {
        return orderRepository.findByUserId(userId);
    }

    // ✅ CANCEL ORDER
    @Transactional
    public void cancelOrder(Long orderId) {

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        // restore product stock
        for (OrderItem item : order.getItems()) {
            Product product = item.getProduct();
            product.setQuantity(product.getQuantity() + item.getQuantity());
            productRepository.save(product);
        }

        order.setStatus("CANCELLED");
        orderRepository.save(order);
    }

    // ✅ REPLACE ORDER
    @Transactional
    public void replaceOrder(Long orderId) {

        Order oldOrder = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        Order newOrder = new Order();
        newOrder.setUserId(oldOrder.getUserId());
        newOrder.setOrderDate(LocalDateTime.now());
        newOrder.setStatus("PLACED");
        newOrder.setPaymentMode("COD");
        newOrder.setPaymentStatus("PENDING");

        List<OrderItem> newItems = new ArrayList<>();
        double total = 0;

        for (OrderItem item : oldOrder.getItems()) {

            OrderItem copy = new OrderItem();
            copy.setOrder(newOrder);
            copy.setProduct(item.getProduct());
            copy.setQuantity(item.getQuantity());
            copy.setPrice(item.getPrice());

            total += item.getPrice() * item.getQuantity();
            newItems.add(copy);
        }

        newOrder.setItems(newItems);
        newOrder.setTotalAmount(total);

        orderRepository.save(newOrder);
    }
}
