package com.product_service.service;

import com.product_service.dto.ProductDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface ProductService {
    List<ProductDto> searchProducts(String keyword);

    Page<ProductDto> searchProducts(String keyword, Pageable pageable);

    ProductDto addProduct(ProductDto productDto);

    void deleteProduct(Integer id);
}
