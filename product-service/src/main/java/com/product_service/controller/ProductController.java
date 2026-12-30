package com.product_service.controller;

import com.product_service.dto.ApiResponse;
import com.product_service.dto.CategoryDto;
import com.product_service.dto.PaginationResponse;
import com.product_service.dto.ProductDto;
import com.product_service.service.CategoryService;
import com.product_service.service.ProductService;
import com.product_service.service.S3Service;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/v1/product")
public class ProductController {

    private CategoryService categoryService;

    private ProductService productService;

    private S3Service s3Service;

    public ProductController(CategoryService categoryService, ProductService productService, S3Service s3Service) {
        this.categoryService = categoryService;
        this.productService = productService;
        this.s3Service = s3Service;
    }

    @PostMapping("/add")
    public ResponseEntity<ApiResponse<String>> addProduct(@RequestBody ProductDto productDto) {
        productService.addProduct(productDto);
        ApiResponse<String> response = new ApiResponse<>();
        response.setMessage("Added");
        response.setStatus(201);
        response.setData("Product is added successfully");
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<ApiResponse<String>> deleteProduct(@PathVariable Integer id) {
        productService.deleteProduct(id);
        ApiResponse<String> response = new ApiResponse<>();
        response.setMessage("Deleted");
        response.setStatus(200);
        response.setData("Product deleted successfully");
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @GetMapping("/list/categories")
    public ResponseEntity<ApiResponse<List<CategoryDto>>> getCategories(){
        List<CategoryDto> categoriesDto = categoryService.findAll();
        ApiResponse<List<CategoryDto>> response = new ApiResponse<>();
        if (categoriesDto != null){
            response.setMessage("All categories data fetched");
            response.setStatus(200);
            response.setData(categoriesDto);
            return new ResponseEntity<>(response, HttpStatus.OK);
        }
        response.setMessage("No categories data found");
        response.setStatus(500);
        response.setData(null);
        return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @GetMapping("/list/search")
    public ResponseEntity<ApiResponse<List<ProductDto>>> searchProducts(@RequestParam String keyword){
        List<ProductDto> productDtos = productService.searchProducts(keyword);
        ApiResponse<List<ProductDto>> response = new ApiResponse<>();
        if (productDtos != null){
            response.setMessage("All data fetched");
            response.setStatus(200);
            response.setData(productDtos);
            return new ResponseEntity<>(response, HttpStatus.OK);
        }
        response.setMessage("No data found");
        response.setStatus(500);
        response.setData(null);
        return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
    }

//(this is for one file upload)
//    @PostMapping("/upload")
//    public ResponseEntity<String> upload(@RequestParam("file") MultipartFile file) {
//        try {
//            String fileName = s3Service.uploadFile(file);
//            return ResponseEntity.ok("uploaded: " + fileName);
//        } catch (Exception e) {
//            return ResponseEntity.internalServerError().body("Upload failed");
//        }
//    }

//(this is for multiple file uploads)
//    @PostMapping("/upload")
//    public ResponseEntity<String> upload(@RequestParam("file") MultipartFile[] files) {
//        ArrayList<String> imagePaths = new ArrayList<>();
//
//        try {
//            for (MultipartFile file : files){
//                String url = s3Service.uploadFile(file);
//                if (url != null){
//                    imagePaths.add(url);
//                }
//            }
//            return ResponseEntity.ok("uploaded: " + imagePaths);
//        } catch (Exception e) {
//            return ResponseEntity.internalServerError().body("Upload failed");
//        }
//    }

    @PostMapping("/upload")
    public ResponseEntity<String> upload(
            @RequestParam("file") MultipartFile[] files,
            @RequestParam("userId") int brandId
            ) {
        ArrayList<String> imagePaths = new ArrayList<>();

        try {
            for (MultipartFile file : files){
                String url = s3Service.uploadFile(file, brandId);
                if (url != null){
                    imagePaths.add(url);
                }
            }
            return ResponseEntity.ok("uploaded: " + imagePaths);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Upload failed");
        }
    }

    @GetMapping("/list/search/pagination")
    public ResponseEntity<PaginationResponse> searchProductsWithPagination(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "0") int pageNo,
            @RequestParam(defaultValue = "2") int pageSize) {

        Pageable pageable = PageRequest.of(
                pageNo,
                pageSize,
                Sort.by("id").ascending()
        );

        Page<ProductDto> productPage = productService.searchProducts(keyword, pageable);
        PaginationResponse response = new PaginationResponse();

        response.setContent(productPage.getContent());
        response.setPageNo(productPage.getNumber());
        response.setPageSize(productPage.getSize());
        response.setTotalElements(productPage.getTotalElements());
        response.setTotalPages(productPage.getTotalPages());
        response.setLast(productPage.isLast());
        response.setFirst(productPage.isFirst());

        return ResponseEntity.ok(response);
    }
}
