package com.example.demo.jws_session10_bai3.dto;

import com.example.demo.jws_session10_bai3.entity.WarehouseKeeper;

public record WarehouseKeeperResponse(Long id, String fullName, String staffCode) {

    public static WarehouseKeeperResponse from(WarehouseKeeper warehouseKeeper) {
        return new WarehouseKeeperResponse(
                warehouseKeeper.getId(),
                warehouseKeeper.getFullName(),
                warehouseKeeper.getStaffCode()
        );
    }
}
