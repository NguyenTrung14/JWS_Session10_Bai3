package com.example.demo.jws_session10_bai3.controller;

import com.example.demo.jws_session10_bai3.dto.InventoryRequest;
import com.example.demo.jws_session10_bai3.dto.ProductResponse;
import com.example.demo.jws_session10_bai3.service.InventoryService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/inventory")
public class InventoryController {

    private final InventoryService inventoryService;

    public InventoryController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    @PostMapping("/import")
    public ProductResponse importProduct(@RequestBody InventoryRequest request) {
        return inventoryService.importProduct(request);
    }

    @PostMapping("/export")
    public ProductResponse exportProduct(@RequestBody InventoryRequest request) {
        return inventoryService.exportProduct(request);
    }

    @GetMapping("/low-stock")
    public List<ProductResponse> getLowStockProducts() {
        return inventoryService.getLowStockProducts();
    }
}
