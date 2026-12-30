package com.order_service.service;

import com.order_service.client.CartFeignClient;
import com.order_service.client.UserFeignClient;
import com.order_service.dto.CartDto;
import com.order_service.dto.CartItemDto;
import com.order_service.dto.UserDto;
import com.order_service.entity.Order;
import com.order_service.entity.OrderItem;
import com.order_service.repository.OrderRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
public class OrderService {
    private final CartFeignClient cartFeignClient;
    private final OrderRepository orderRepository;
    private final UserFeignClient userFeignClient;

    public OrderService(CartFeignClient cartFeignClient, OrderRepository orderRepository, UserFeignClient userFeignClient) {
        this.cartFeignClient = cartFeignClient;
        this.orderRepository = orderRepository;
        this.userFeignClient = userFeignClient;
    }

    public Order placeOrder(String uuid, String token) {

        // 1.Fetch Cart from Cart Service
        CartDto cart = cartFeignClient.getCart(uuid);

        if (cart == null || cart.getItems().isEmpty()) {
            throw new RuntimeException("Cart is empty");
        }

        // 2.Create Order
        Order order = new Order();
        UserDto user = userFeignClient.getCurrentUser(token);
        cartFeignClient.updateCartUserId(uuid, user.getId(), token);

        order.setCartUuid(uuid);
        order.setUserId(user.getId());
        order.setName(user.getName());
        order.setEmail(user.getEmail());
        order.setMobileNo(user.getMobileNo());
        order.setStatus("CREATED");

        BigDecimal total = BigDecimal.ZERO;

        // 3.Convert CartItems -> OrderItems
        for (CartItemDto cartItem : cart.getItems()) {

            OrderItem orderItem = new OrderItem();

            orderItem.setProductId(cartItem.getProductId());
            orderItem.setBrandId(cartItem.getBrandId());
            orderItem.setQuantity(cartItem.getQuantity());
            orderItem.setPrice(cartItem.getPrice());
            orderItem.setOrder(order);

            order.getItems().add(orderItem);

            total = total.add(
                    cartItem.getPrice().multiply(BigDecimal.valueOf(cartItem.getQuantity())
                    )
            );
        }

        order.setTotalAmount(total);

        // 4.save order
        Order savedOrder = orderRepository.save(order);

        // 5.Clear Cart via API
        cartFeignClient.clearCart(uuid, token);

        return savedOrder;
    }

    public boolean markOrderStatus(long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found"));
        // Already completed check
        if (order.getStatus().equals("Completed")) {
            return false;
        }
        order.setStatus("Completed");
        orderRepository.save(order);

        return true;
    }

    public boolean markOrderAsIncomplete(long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        if (order.getStatus().equals("Completed")) {
            return false;
        }

        order.setStatus("InComplete");
        orderRepository.save(order);

        return true;
    }

    public Order getOrderById(Long orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));
    }
}
