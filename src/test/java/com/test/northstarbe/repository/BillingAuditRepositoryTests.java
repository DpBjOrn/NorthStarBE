package com.test.northstarbe.repository;

import com.test.northstarbe.billing.entity.BillingAudit;
import com.test.northstarbe.billing.repository.BillingAuditRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static org.junit.jupiter.api.Assertions.assertTrue;

class BillingAuditRepositoryTests extends OracleRepositoryTestSupport {
    @Autowired BillingAuditRepository repository;

    @Test
    void persistsBillingAuditInOracle() {
        BillingAudit audit = new BillingAudit(); audit.correlationId = token; audit.eventType = "TEST"; audit.serviceName = "test"; audit.status = "SUCCESS"; audit.message = "Oracle repository test";
        BillingAudit saved = repository.saveAndFlush(audit);
        assertTrue(repository.findById(saved.id).isPresent());
    }
}
