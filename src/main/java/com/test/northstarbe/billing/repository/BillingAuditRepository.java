package com.test.northstarbe.billing.repository;

import com.test.northstarbe.billing.entity.BillingAudit;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BillingAuditRepository extends JpaRepository<BillingAudit, Long> {}
