package com.order_service.controller;

import com.order_service.entity.Order;
import com.order_service.service.OrderService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/order")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping("/place")
    public ResponseEntity<?> placeOrder(@RequestHeader("X-CART-ID") String uuid,
                                        @RequestHeader("Authorization") String token) {

        Order order = orderService.placeOrder(uuid, token);

        return ResponseEntity.ok(Map.of(
                "message", "Order Placed Successfully",
                "OrderId", order.getId(),
                "totalAmount", order.getTotalAmount()
        ));
    }

//because of feign client we use string not ResponseEntity
    @PutMapping("/{orderId}")
    public boolean updateOrderStatus(@PathVariable long orderId){
        boolean status = orderService.markOrderStatus(orderId);
        return status;
    }

    @PutMapping("/{orderId}/incomplete")
    public boolean markOrderAsIncomplete(@PathVariable long orderId) {
        boolean status = orderService.markOrderAsIncomplete(orderId);
        return status;
    }

    @GetMapping("/{orderId}")
    public Order getOrderById(@PathVariable Long orderId) {
        return orderService.getOrderById(orderId);
    }

}

