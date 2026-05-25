package com.example.demo.jws_session10_bai3.dto;

import com.example.demo.jws_session10_bai3.entity.Product;

public record ProductResponse(Long id, String name, Long quantity, String sku) {

    public static ProductResponse from(Product product) {
        return new ProductResponse(
                product.getId(),
                product.getName(),
                product.getQuantity(),
                product.getSku()
        );
    }
}
