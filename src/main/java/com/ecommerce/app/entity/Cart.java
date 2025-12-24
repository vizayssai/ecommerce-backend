package com.ecommerce.app.entity;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.*;

@Entity
@Table(name = "carts")
public class Cart {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long userId;

    @OneToMany(
        mappedBy = "cart",
        cascade = CascadeType.ALL,
        orphanRemoval = true
    )
    private List<CartItem> items = new ArrayList<>();

    // ✅ VERY IMPORTANT METHOD
    public void clearItems() {
        for (CartItem item : items) {
            item.setCart(null);   // 🔥 break relationship
        }
        items.clear();           // 🔥 remove from collection
    }

    // getters & setters
    public Long getId() {
        return id;
    }

    public Long getUserId() {
        return userId;
    }

    public List<CartItem> getItems() {
        return items;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }
}
