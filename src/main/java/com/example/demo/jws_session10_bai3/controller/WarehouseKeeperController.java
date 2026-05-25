package com.example.demo.jws_session10_bai3.controller;

import com.example.demo.jws_session10_bai3.dto.WarehouseKeeperRequest;
import com.example.demo.jws_session10_bai3.dto.WarehouseKeeperResponse;
import com.example.demo.jws_session10_bai3.service.WarehouseKeeperService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/keepers")
public class WarehouseKeeperController {

    private final WarehouseKeeperService warehouseKeeperService;

    public WarehouseKeeperController(WarehouseKeeperService warehouseKeeperService) {
        this.warehouseKeeperService = warehouseKeeperService;
    }

    @PostMapping
    public ResponseEntity<WarehouseKeeperResponse> createWarehouseKeeper(@RequestBody WarehouseKeeperRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(warehouseKeeperService.createWarehouseKeeper(request));
    }
}
