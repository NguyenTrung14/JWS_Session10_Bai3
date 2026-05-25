package com.example.demo.jws_session10_bai3.repository;

import com.example.demo.jws_session10_bai3.entity.Product;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProductRepository extends JpaRepository<Product, Long> {

    Optional<Product> findBySku(String sku);

    List<Product> findByQuantityLessThan(Long quantity);

    @Query("select p.quantity from Product p where p.sku = :sku")
    Optional<Long> findQuantityBySku(@Param("sku") String sku);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
            update Product p
            set p.quantity = p.quantity - :quantity
            where p.sku = :sku and p.quantity >= :quantity
            """)
    int decreaseQuantityBySku(@Param("sku") String sku, @Param("quantity") Long quantity);
}
