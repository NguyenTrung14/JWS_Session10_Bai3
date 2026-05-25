package com.example.demo.jws_session10_bai3.service;

import com.example.demo.jws_session10_bai3.dto.InventoryRequest;
import com.example.demo.jws_session10_bai3.dto.ProductResponse;
import com.example.demo.jws_session10_bai3.entity.Product;
import com.example.demo.jws_session10_bai3.entity.WarehouseKeeper;
import com.example.demo.jws_session10_bai3.repository.ProductRepository;
import com.example.demo.jws_session10_bai3.repository.WarehouseKeeperRepository;
import java.util.List;
import java.util.NoSuchElementException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class InventoryService {

    private static final Logger LOGGER = LoggerFactory.getLogger(InventoryService.class);
    private static final long LOW_STOCK_THRESHOLD = 5L;

    private final ProductRepository productRepository;
    private final WarehouseKeeperRepository warehouseKeeperRepository;

    public InventoryService(
            ProductRepository productRepository,
            WarehouseKeeperRepository warehouseKeeperRepository
    ) {
        this.productRepository = productRepository;
        this.warehouseKeeperRepository = warehouseKeeperRepository;
    }

    @Transactional
    public ProductResponse importProduct(InventoryRequest request) {
        String sku = requireText(request.sku(), "SKU không được để trống.");
        Long quantity = requirePositiveQuantity(request.quantity());
        WarehouseKeeper keeper = findKeeper(request.keeperId());
        Product product = productRepository.findBySku(sku)
                .orElseThrow(() -> new NoSuchElementException("Không tìm thấy mã SKU: " + sku));

        product.setQuantity(product.getQuantity() + quantity);
        Product savedProduct = productRepository.save(product);

        LOGGER.info(
                "Nhân viên kho {} ({}) nhập {} sản phẩm SKU {}. Tồn kho mới: {}.",
                keeper.getFullName(),
                keeper.getStaffCode(),
                quantity,
                sku,
                savedProduct.getQuantity()
        );
        return ProductResponse.from(savedProduct);
    }

    @Transactional
    public ProductResponse exportProduct(InventoryRequest request) {
        String sku = requireText(request.sku(), "SKU không được để trống.");
        Long quantity = requirePositiveQuantity(request.quantity());
        WarehouseKeeper keeper = findKeeper(request.keeperId());

        Long currentQuantity = productRepository.findQuantityBySku(sku)
                .orElseThrow(() -> new NoSuchElementException("Không tìm thấy mã SKU: " + sku));
        if (currentQuantity < quantity) {
            throw new IllegalArgumentException("Số lượng xuất hàng vượt quá tồn kho hiện tại!");
        }

        int updatedRows = productRepository.decreaseQuantityBySku(sku, quantity);
        if (updatedRows == 0) {
            throw new OptimisticLockingFailureException("Xung đột dữ liệu khi xuất kho SKU: " + sku);
        }

        Product updatedProduct = productRepository.findBySku(sku)
                .orElseThrow(() -> new NoSuchElementException("Không tìm thấy mã SKU: " + sku));
        LOGGER.info(
                "Nhân viên kho {} ({}) xuất {} sản phẩm SKU {}. Tồn kho mới: {}.",
                keeper.getFullName(),
                keeper.getStaffCode(),
                quantity,
                sku,
                updatedProduct.getQuantity()
        );
        return ProductResponse.from(updatedProduct);
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> getLowStockProducts() {
        List<ProductResponse> lowStockProducts = productRepository.findByQuantityLessThan(LOW_STOCK_THRESHOLD)
                .stream()
                .map(ProductResponse::from)
                .toList();
        LOGGER.info("Kiểm kê kho phát hiện {} sản phẩm có tồn kho dưới {}.", lowStockProducts.size(), LOW_STOCK_THRESHOLD);
        return lowStockProducts;
    }

    private WarehouseKeeper findKeeper(Long keeperId) {
        if (keeperId == null) {
            throw new IllegalArgumentException("Mã nhân viên kho không được để trống.");
        }
        return warehouseKeeperRepository.findById(keeperId)
                .orElseThrow(() -> new NoSuchElementException("Không tìm thấy mã nhân viên kho: " + keeperId));
    }

    private Long requirePositiveQuantity(Long quantity) {
        if (quantity == null || quantity <= 0) {
            throw new IllegalArgumentException("Số lượng thao tác kho phải lớn hơn 0.");
        }
        return quantity;
    }

    private String requireText(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(message);
        }
        return value.trim();
    }
}
