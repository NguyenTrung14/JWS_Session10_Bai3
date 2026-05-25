package com.example.demo.jws_session10_bai3.repository;

import com.example.demo.jws_session10_bai3.entity.WarehouseKeeper;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WarehouseKeeperRepository extends JpaRepository<WarehouseKeeper, Long> {

    Optional<WarehouseKeeper> findByStaffCode(String staffCode);
}
