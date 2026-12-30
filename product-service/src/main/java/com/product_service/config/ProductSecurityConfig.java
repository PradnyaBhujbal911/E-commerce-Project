package com.product_service.config;

import com.product_service.filter.JwtFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class ProductSecurityConfig {

    private JwtFilter jwtFilter;

    public ProductSecurityConfig(JwtFilter jwtFilter) {
        this.jwtFilter = jwtFilter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http){
        http
                .csrf(csrf->csrf.disable())
                .authorizeHttpRequests(
                req->{
                    req.requestMatchers(
                                    "/api/v1/product/list/categories",
                                    "/api/v1/product/list/search",
                                    "/api/v1/product/list/search/pagination"
                            ).permitAll()
                            .requestMatchers("/api/v1/product/add", "/api/v1/product/upload",
                                    "/api/v1/product/delete/**").hasRole("STORE")
                            .anyRequest().authenticated();
                }
        ).addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
