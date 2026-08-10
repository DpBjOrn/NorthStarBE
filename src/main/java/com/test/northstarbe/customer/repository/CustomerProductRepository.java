package com.test.northstarbe.customer.repository; import com.test.northstarbe.customer.entity.CustomerProduct; import org.springframework.data.jpa.repository.JpaRepository; import java.util.*;
public interface CustomerProductRepository extends JpaRepository<CustomerProduct,Long>{ List<CustomerProduct> findByCustomerId(String customerId); }
