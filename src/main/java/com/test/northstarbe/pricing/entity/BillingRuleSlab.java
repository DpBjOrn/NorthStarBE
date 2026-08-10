package com.test.northstarbe.pricing.entity;
import jakarta.persistence.*; import java.math.BigDecimal;
@Entity @Table(name="billing_rule_slabs") public class BillingRuleSlab { @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id; @ManyToOne public BillingRule rule; @Column(precision=19,scale=2) public BigDecimal amountFrom,amountTo,chargeAmount,ratePerUnit; public int sortOrder; public boolean contains(BigDecimal amount){return amount.compareTo(amountFrom)>=0&&(amountTo==null||amount.compareTo(amountTo)<=0);}}
