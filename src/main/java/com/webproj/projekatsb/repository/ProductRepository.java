package com.webproj.projekatsb.repository;

import com.webproj.projekatsb.model.Product;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;
import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {

    List<Product> findByNameContainingIgnoreCase(String name, Sort sort);
    List<Product> findByCodeContainingIgnoreCase(String code, Sort sort);
    List<Product> findByFactory_NameContainingIgnoreCase(String factoryName, Sort sort);
    List<Product> findByPriceBetween(BigDecimal min, BigDecimal max, Sort sort);
    List<Product> findByStockGreaterThanEqual(Integer stock, Sort sort);

    @Query("SELECT SUM(p.price * p.stock) FROM Product p")
    BigDecimal totalStockValue();
}