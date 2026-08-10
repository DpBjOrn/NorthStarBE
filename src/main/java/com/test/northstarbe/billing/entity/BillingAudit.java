package com.test.northstarbe.billing.entity;
import jakarta.persistence.*; import java.time.Instant;
@Entity @Table(name="billing_audits") public class BillingAudit { @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id; public String correlationId,eventType,serviceName,status,message; public Long billId; public Instant eventTimestamp=Instant.now(); @Column(length=2000) public String requestPayload,responsePayload; }
