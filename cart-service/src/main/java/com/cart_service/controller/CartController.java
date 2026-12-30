package com.cart_service.controller;

import com.cart_service.dto.AddToCartRequest;
import com.cart_service.entity.Cart;
import com.cart_service.repository.CartRepository;
import com.cart_service.service.CartService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;

@RestController
@RequestMapping("/api/v1/cart")
public class CartController {

    @Value("${jwt.secret-key}")
    private String jwtSecretKey;

    private final CartService cartService;
    private CartRepository cartRepository;

    public CartController(CartService cartService, CartRepository cartRepository) {
        this.cartService = cartService;
        this.cartRepository = cartRepository;
    }

    @PostMapping("/add")
    public ResponseEntity<String> addToCart(
            @RequestHeader(value = "X-CART-ID", required = false) String uuid,
            @RequestHeader(value = "Authorization", required = false) String token,
            @RequestBody AddToCartRequest request
    ) {

        // Get User ID from JWT
        Long userId = null;

        if (token != null && token.startsWith("Bearer ")) {
            userId = JWT.require(Algorithm.HMAC256(jwtSecretKey))
                    .build()
                    .verify(token.substring(7))
                    .getClaim("userId")
                    .asLong();
        }

        Cart cart = cartService.addToCart(uuid, request, userId);

        HttpHeaders headers = new HttpHeaders();
        headers.set("X-CART-ID", cart.getUuid());

        return ResponseEntity.ok()
                .headers(headers)
                .body("Product added to cart");
    }

    @GetMapping("/{uuid}")
    public Cart getCart(@PathVariable String uuid) {
        return cartRepository.findByUuid(uuid)
                .orElseThrow(() -> new RuntimeException("Cart not found"));
    }

    //clear cart
    @DeleteMapping("/{uuid}/clear")
    public void clearCart(@PathVariable String uuid) {
        Cart cart = cartRepository.findByUuid(uuid)
                .orElseThrow(() -> new RuntimeException("Cart not found"));
        cart.getItems().clear();
        cartRepository.save(cart);
    }

    @PutMapping("/{uuid}/user/{userId}")
    public void updateCartUserId(
            @PathVariable String uuid,
            @PathVariable Long userId,
            @RequestHeader("Authorization") String token) {

        cartService.updateCartUserId(uuid, userId);
    }
}