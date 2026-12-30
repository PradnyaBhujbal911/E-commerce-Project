package com.payment_service.feign;

import com.payment_service.dto.OrderDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;

@FeignClient(name = "order-service", url = "http://localhost:8084")
public interface OrderClient {
    @PutMapping("/api/v1/order/{orderId}")
    public boolean updateOrderStatus(@PathVariable long orderId);

    @GetMapping("/api/v1/order/{orderId}")
    public OrderDto getOrderById(@PathVariable Long orderId);

}
