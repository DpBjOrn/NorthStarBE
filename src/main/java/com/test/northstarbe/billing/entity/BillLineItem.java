package com.test.northstarbe.billing.entity;
import com.test.northstarbe.billing.entity.Bill;
import jakarta.persistence.*; import java.math.BigDecimal;
@Entity @Table(name="bill_line_items") public class BillLineItem { @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id; @ManyToOne public Bill bill; public Long transactionId,ruleId; public String accountNumber,productCode,transactionType,description; public Integer ruleVersion,quantity; @Column(precision=19,scale=2) public BigDecimal calculatedAmount; @Column(length=2000) public String calculationDetails; }
