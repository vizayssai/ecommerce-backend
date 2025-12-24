package com.ecommerce.app.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ecommerce.app.entity.Cart;
import com.ecommerce.app.entity.CartItem;
import com.ecommerce.app.entity.Product;
import com.ecommerce.app.entity.User;
import com.ecommerce.app.repository.CartRepository;
import com.ecommerce.app.repository.ProductRepository;
import com.ecommerce.app.repository.UserRepository;

@Service
@Transactional
public class CartService {

    private final CartRepository cartRepo;
    private final ProductRepository productRepo;
    private final UserRepository userRepo;

    public CartService(
            CartRepository cartRepo,
            ProductRepository productRepo,
            UserRepository userRepo) {

        this.cartRepo = cartRepo;
        this.productRepo = productRepo;
        this.userRepo = userRepo;
    }

    // 🔥 ADD TO CART (JWT BASED)
    public Cart addToCart(String email, Long productId, int quantity) {

        if (quantity <= 0) {
            throw new RuntimeException("Quantity must be greater than zero");
        }

        // ✅ Find user by email (from JWT)
        User user = userRepo.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Long userId = user.getId();

        // ✅ Get or create cart
        Cart cart = cartRepo.findByUserIdWithItems(userId);
        if (cart == null) {
            cart = new Cart();
            cart.setUserId(userId);
            cart = cartRepo.save(cart);
        }

        // ✅ Get product
        Product product = productRepo.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        int alreadyInCart = cart.getItems().stream()
                .filter(i -> i.getProduct().getId().equals(productId))
                .mapToInt(CartItem::getQuantity)
                .sum();

        if (alreadyInCart + quantity > product.getQuantity()) {
            throw new RuntimeException(
                    "Only " + product.getQuantity() + " items available");
        }

        // ✅ Update quantity if exists
        for (CartItem item : cart.getItems()) {
            if (item.getProduct().getId().equals(productId)) {
                item.setQuantity(item.getQuantity() + quantity);
                return cartRepo.save(cart);
            }
        }

        // ✅ Add new item
        CartItem newItem = new CartItem();
        newItem.setCart(cart);
        newItem.setProduct(product);
        newItem.setQuantity(quantity);

        cart.getItems().add(newItem);
        return cartRepo.save(cart);
    }

    // 🔥 VIEW CART (JWT BASED)
    public Cart viewCart(String email) {

        User user = userRepo.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return cartRepo.findByUserIdWithItems(user.getId());
    }

 // 🔥 REMOVE ITEM FROM CART (JWT BASED)
    public Cart removeFromCart(String email, Long productId) {

        // 1️⃣ Find user
        User user = userRepo.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // 2️⃣ Get cart with items
        Cart cart = cartRepo.findByUserIdWithItems(user.getId());

        if (cart == null) {
            throw new RuntimeException("Cart not found");
        }

        // 3️⃣ Remove item by productId
        boolean removed = cart.getItems().removeIf(
                item -> item.getProduct().getId().equals(productId)
        );

        if (!removed) {
            throw new RuntimeException("Product not found in cart");
        }

        // 4️⃣ Save and return updated cart
        return cartRepo.save(cart);
    }
    
 // 🔥 DECREASE QUANTITY
    public Cart decreaseQuantity(String email, Long productId) {

        User user = userRepo.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Cart cart = cartRepo.findByUserIdWithItems(user.getId());

        if (cart == null) {
            throw new RuntimeException("Cart not found");
        }

        cart.getItems().removeIf(item -> {
            if (item.getProduct().getId().equals(productId)) {
                if (item.getQuantity() > 1) {
                    item.setQuantity(item.getQuantity() - 1);
                    return false;
                }
                // quantity == 1 → remove item
                return true;
            }
            return false;
        });

        return cartRepo.save(cart);
    }


}
