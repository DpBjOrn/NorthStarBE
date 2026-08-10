package com.test.northstarbe.product.repository;

import com.test.northstarbe.product.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<Product, String> {
}
