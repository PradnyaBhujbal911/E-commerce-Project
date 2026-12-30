package com.order_service.client;

import com.order_service.dto.UserDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;

@FeignClient(name = "auth-service", url = "http://localhost:8086")
public interface UserFeignClient {

    @GetMapping("/api/v1/auth/me")
    public UserDto getCurrentUser(@RequestHeader("Authorization") String token);
}
