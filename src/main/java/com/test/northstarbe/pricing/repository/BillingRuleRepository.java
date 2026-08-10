package com.test.northstarbe.pricing.repository;

import com.test.northstarbe.pricing.entity.BillingRule;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface BillingRuleRepository extends JpaRepository<BillingRule, Long> {
    List<BillingRule> findByProductCodeAndTransactionType(String productCode, String transactionType);
}
