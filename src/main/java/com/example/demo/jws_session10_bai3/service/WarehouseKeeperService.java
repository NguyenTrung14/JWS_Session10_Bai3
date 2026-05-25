package com.example.demo.jws_session10_bai3.service;

import com.example.demo.jws_session10_bai3.dto.WarehouseKeeperRequest;
import com.example.demo.jws_session10_bai3.dto.WarehouseKeeperResponse;
import com.example.demo.jws_session10_bai3.entity.WarehouseKeeper;
import com.example.demo.jws_session10_bai3.repository.WarehouseKeeperRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class WarehouseKeeperService {

    private static final Logger LOGGER = LoggerFactory.getLogger(WarehouseKeeperService.class);

    private final WarehouseKeeperRepository warehouseKeeperRepository;

    public WarehouseKeeperService(WarehouseKeeperRepository warehouseKeeperRepository) {
        this.warehouseKeeperRepository = warehouseKeeperRepository;
    }

    @Transactional
    public WarehouseKeeperResponse createWarehouseKeeper(WarehouseKeeperRequest request) {
        String fullName = requireText(request.resolvedFullName(), "Tên nhân viên kho không được để trống.");
        String staffCode = requireText(request.staffCode(), "Mã nhân viên kho không được để trống.");

        WarehouseKeeper savedKeeper = warehouseKeeperRepository.save(new WarehouseKeeper(fullName, staffCode));
        LOGGER.info("Tạo mới nhân viên kho {} - {}.", savedKeeper.getStaffCode(), savedKeeper.getFullName());
        return WarehouseKeeperResponse.from(savedKeeper);
    }

    private String requireText(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(message);
        }
        return value.trim();
    }
}
