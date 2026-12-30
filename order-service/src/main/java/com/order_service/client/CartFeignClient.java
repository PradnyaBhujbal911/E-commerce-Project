package com.order_service.client;

import com.order_service.dto.CartDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(name = "cart-service", url = "http://localhost:8083")
public interface CartFeignClient {

        @GetMapping("/api/v1/cart/{uuid}")
        CartDto getCart(@PathVariable String uuid);

        @DeleteMapping("/api/v1/cart/{uuid}/clear")
        void clearCart(
                @PathVariable String uuid,
                @RequestHeader("Authorization") String token
        );

        @PutMapping("/api/v1/cart/{uuid}/user/{userId}")
        void updateCartUserId(
                @PathVariable String uuid,
                @PathVariable Long userId,
                @RequestHeader("Authorization") String token
        );
}
