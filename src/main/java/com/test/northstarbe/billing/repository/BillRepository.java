package com.test.northstarbe.billing.repository;

import com.test.northstarbe.billing.entity.Bill;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface BillRepository extends JpaRepository<Bill, Long> {
    boolean existsByCustomerIdAndBillMonthAndBillYear(String customerId, int billMonth, int billYear);

    @Override
    @EntityGraph(attributePaths = "lineItems")
    Optional<Bill> findById(Long id);

    @EntityGraph(attributePaths = "lineItems")
    Optional<Bill> findByCustomerIdAndBillMonthAndBillYear(String customerId, int billMonth, int billYear);

    List<Bill> findByBillEndDateBetweenOrderByGeneratedAtDesc(LocalDate from, LocalDate to);
}
