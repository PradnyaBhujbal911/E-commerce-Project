package com.cart_service.service;

import com.cart_service.dto.AddToCartRequest;
import com.cart_service.entity.Cart;
import com.cart_service.entity.CartItem;
import com.cart_service.repository.CartRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;

@Service
public class CartService {

    private final CartRepository cartRepository;

    public CartService(CartRepository cartRepository) {
        this.cartRepository = cartRepository;
    }

    public Cart addToCart(String uuid, AddToCartRequest request, Long userId) {

        Cart cart;

        if (uuid != null && !uuid.isEmpty()) {

            cart = cartRepository.findByUuid(uuid)
                    .orElseGet(() -> {
                        Cart newCart = new Cart();
                        newCart.setUuid(uuid);
                        return newCart;
                    });

        } else if (userId != null) {

            cart = cartRepository.findByUserId(userId)
                    .orElseGet(() -> {
                        Cart newCart = new Cart();
                        newCart.setUuid(UUID.randomUUID().toString());
                        return newCart;
                    });

        } else {

            cart = new Cart();
            cart.setUuid(UUID.randomUUID().toString());
        }

        if (userId != null) {
            cart.setUserId(userId);
        }

        // 3. Check if product already exists

//        CartItem existingItem = null;
//        for (CartItem item : cart.getItems()) {
//            if (item.getProductId().equals(request.getProductId())) {
//                existingItem = item;
//                break;
//            }
//        }
        Optional<CartItem> existingItem = cart.getItems().stream()
                .filter(item -> item.getProductId().equals(request.getProductId()))
                .findFirst();

        if (existingItem.isPresent()) {
            CartItem item = existingItem.get();
            item.setQuantity(item.getQuantity() + request.getQuantity());
        } else {
            CartItem newItem = new CartItem();
            newItem.setProductId(request.getProductId());
            newItem.setBrandId(request.getBrandId());
            newItem.setQuantity(request.getQuantity());
            newItem.setPrice(request.getPrice());
            newItem.setCart(cart);

            cart.getItems().add(newItem);
        }

        return cartRepository.save(cart);
    }

    public void updateCartUserId(String uuid, Long userId) {
        Cart cart = cartRepository.findByUuid(uuid)
                .orElseThrow(() -> new RuntimeException("Cart not found"));

        cart.setUserId(userId);
        cartRepository.save(cart);
    }
}
