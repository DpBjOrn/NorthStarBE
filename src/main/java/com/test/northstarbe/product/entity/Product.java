package com.test.northstarbe.product.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "products")
public class Product {
    @Id
    @Column(name = "product_code", length = 50)
    public String productCode;

    @Column(name = "product_name", nullable = false, length = 200)
    public String productName;

    @Column(length = 1000)
    public String description;

    @Column(nullable = false, length = 50)
    public String category;

    @Column(nullable = false, length = 20)
    public String status = "ACTIVE";

    @Column(nullable = false)
    public Instant createdAt = Instant.now();

    public Instant updatedAt = Instant.now();

    public boolean isActive() {
        return "ACTIVE".equals(status);
    }
}
