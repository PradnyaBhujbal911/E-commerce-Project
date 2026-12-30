package com.product_service.service;

import com.product_service.dto.BrandDto;
import com.product_service.dto.ProductDto;
import com.product_service.entity.Brand;
import com.product_service.entity.Product;
import com.product_service.entity.SubCategory;
import com.product_service.mapper.ProductMapper;
import com.product_service.repository.BrandRepository;
import com.product_service.repository.ProductRepository;
import com.product_service.repository.SubCategoryRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class ProductServiceImpl implements ProductService{

    private ProductRepository productRepository;

    private SubCategoryRepository subCategoryRepository;

    private BrandRepository brandRepository;

    public ProductServiceImpl(ProductRepository productRepository, SubCategoryRepository subCategoryRepository, BrandRepository brandRepository) {
        this.productRepository = productRepository;
        this.subCategoryRepository = subCategoryRepository;
        this.brandRepository = brandRepository;
    }

    @Override
    public List<ProductDto> searchProducts(String keyword) {
        List<Product> products = productRepository.searchProducts(keyword);
        List<ProductDto> productDtos = new ArrayList<>();

        for (Product p: products){
            productDtos.add(ProductMapper.convertProductToDto(p));
        }
        return productDtos;
    }

    @Override
    public Page<ProductDto> searchProducts(String keyword, Pageable pageable) {
        Page<Product> productPage = productRepository.searchProducts(keyword, pageable);
        List<ProductDto> productDtos = new ArrayList<>();

        for (Product product : productPage.getContent()) {
            ProductDto productDto = ProductMapper.convertProductToDto(product);

            productDtos.add(productDto);
        }

        return new PageImpl<>(
                productDtos,
                pageable,
                productPage.getTotalElements()
        );
    }

    @Override
    public ProductDto addProduct(ProductDto productDto) {

        Product product = new Product();
        product.setName(productDto.getName());

        SubCategory subCategory = subCategoryRepository
                .findById(productDto.getSubCategoryDto().getId().longValue())
                .orElseThrow(() -> new RuntimeException("SubCategory not found"));

        product.setSubCategory(subCategory);

        for (BrandDto brandDto : productDto.getBrands()) {

            Brand brand = new Brand();
            brand.setName(brandDto.getName());
            brand.setPrice(brandDto.getPrice());
            brand.setProduct(product);

            product.getBrands().add(brand);
        }

        Product savedProduct = productRepository.save(product);

        return ProductMapper.convertProductToDto(savedProduct);
    }

    @Override
    public void deleteProduct(Integer id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        productRepository.delete(product);
    }
}
