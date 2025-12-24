package com.ecommerce.app.controller;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.ecommerce.app.dto.AddToCartRequest;
import com.ecommerce.app.entity.Cart;
import com.ecommerce.app.service.CartService;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    // 🔥 ADD TO CART (JWT BASED)
    @PostMapping("/add")
    public Cart addToCart(
            @RequestBody AddToCartRequest request,
            Authentication authentication) {

        // email comes from JWT
        String email = authentication.getName();

        return cartService.addToCart(
                email,                  // 👈 from JWT
                request.getProductId(),
                request.getQuantity()
        );
    }

    // 🔥 VIEW CART (JWT BASED)
    @GetMapping
    public Cart viewCart(Authentication authentication) {

        String email = authentication.getName();

        return cartService.viewCart(email);
    }
 // 🔥 REMOVE ITEM FROM CART (JWT BASED)
    @DeleteMapping("/remove/{productId}")
    public Cart removeFromCart(
            @PathVariable Long productId,
            Authentication authentication) {

        String email = authentication.getName();

        return cartService.removeFromCart(email, productId);
    }
 // 🔥 DECREASE QUANTITY (JWT BASED)
    @PutMapping("/decrease/{productId}")
    public Cart decreaseQuantity(
            @PathVariable Long productId,
            Authentication authentication) {

        String email = authentication.getName();
        return cartService.decreaseQuantity(email, productId);
    }


}
