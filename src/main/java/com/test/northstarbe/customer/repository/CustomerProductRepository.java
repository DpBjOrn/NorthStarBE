package com.test.northstarbe.customer.repository;

import com.test.northstarbe.customer.entity.CustomerProduct;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CustomerProductRepository extends JpaRepository<CustomerProduct, Long> {
    List<CustomerProduct> findByCustomerId(String customerId);
    List<CustomerProduct> findByCustomerIdAndAccountNumberAndProductCode(String customerId, String accountNumber, String productCode);
}
