package com.webproj.projekatsb.repository;

import com.webproj.projekatsb.model.ProductRequest;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRequestRepository extends JpaRepository<ProductRequest, Long> {
}