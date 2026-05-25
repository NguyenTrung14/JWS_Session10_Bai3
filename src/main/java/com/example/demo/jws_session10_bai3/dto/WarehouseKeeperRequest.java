package com.example.demo.jws_session10_bai3.dto;

public record WarehouseKeeperRequest(String fullName, String staffCode, String name) {

    public String resolvedFullName() {
        return fullName != null && !fullName.isBlank() ? fullName : name;
    }
}
