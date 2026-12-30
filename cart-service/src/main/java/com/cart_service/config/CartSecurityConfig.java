package com.cart_service.config;

import com.cart_service.filter.JwtFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class CartSecurityConfig {

    private final JwtFilter jwtFilter;

    public CartSecurityConfig(JwtFilter jwtFilter) {
        this.jwtFilter = jwtFilter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(req -> {
                    req.requestMatchers("/api/v1/cart/add").permitAll()
                            .requestMatchers(HttpMethod.GET, "/api/v1/cart/*").permitAll()
                            .requestMatchers(HttpMethod.DELETE, "/api/v1/cart/*/clear").permitAll()
                            .requestMatchers(HttpMethod.PUT, "/api/v1/cart/*/user/*").permitAll()
                            .anyRequest().authenticated();
                })
                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
