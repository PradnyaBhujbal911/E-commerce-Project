package com.product_service.dto;

import com.product_service.entity.Image;
import com.product_service.entity.Size;

import java.math.BigDecimal;
import java.util.LinkedHashSet;
import java.util.Set;

public class BrandDto {
    private Integer id;
    private String name;
    private BigDecimal price;
    private Set<Size> sizes = new LinkedHashSet<>();
    private Set<Image> images = new LinkedHashSet<>();

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public Set<Size> getSizes() {
        return sizes;
    }

    public void setSizes(Set<Size> sizes) {
        this.sizes = sizes;
    }

    public Set<Image> getImages() {
        return images;
    }

    public void setImages(Set<Image> images) {
        this.images = images;
    }
}
