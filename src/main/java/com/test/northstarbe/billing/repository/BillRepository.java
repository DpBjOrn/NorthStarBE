package com.test.northstarbe.billing.repository;

import com.test.northstarbe.billing.entity.Bill;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface BillRepository extends JpaRepository<Bill, Long> {
    boolean existsByCustomerIdAndBillMonthAndBillYear(String customerId, int billMonth, int billYear);
    Optional<Bill> findByCustomerIdAndBillMonthAndBillYear(String customerId, int billMonth, int billYear);
}
