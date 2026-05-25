package com.example.demo.jws_session10_bai3.service;

import com.example.demo.jws_session10_bai3.dto.ProductRequest;
import com.example.demo.jws_session10_bai3.dto.ProductResponse;
import com.example.demo.jws_session10_bai3.entity.Product;
import com.example.demo.jws_session10_bai3.repository.ProductRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProductService {

    private static final Logger LOGGER = LoggerFactory.getLogger(ProductService.class);

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Transactional
    public ProductResponse createProduct(ProductRequest request) {
        String name = requireText(request.name(), "Tên hàng hóa không được để trống.");
        String sku = requireText(request.sku(), "SKU không được để trống.");
        Long quantity = request.quantity();
        if (quantity == null || quantity < 0) {
            throw new IllegalArgumentException("Số lượng khởi tạo phải lớn hơn hoặc bằng 0.");
        }

        Product savedProduct = productRepository.save(new Product(name, quantity, sku));
        LOGGER.info("Tạo mới hàng hóa SKU {} với số lượng {}.", savedProduct.getSku(), savedProduct.getQuantity());
        return ProductResponse.from(savedProduct);
    }

    private String requireText(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(message);
        }
        return value.trim();
    }
}
