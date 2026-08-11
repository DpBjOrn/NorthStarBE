package com.test.northstarbe.customer.repository; import com.test.northstarbe.customer.entity.Customer; import org.springframework.data.jpa.repository.JpaRepository;
public interface CustomerRepository extends JpaRepository<Customer,String>{
    long countByStatus(String status);
}
