package com.test.northstarbe.billing.service;

import com.test.northstarbe.billing.entity.*;
import com.test.northstarbe.billing.repository.*;
import com.test.northstarbe.billing.strategy.*;
import com.test.northstarbe.customer.entity.*;
import com.test.northstarbe.customer.repository.*;
import com.test.northstarbe.pricing.entity.*;
import com.test.northstarbe.pricing.service.PricingService;
import com.test.northstarbe.shared.ApiException;
import com.test.northstarbe.transactions.entity.*;
import com.test.northstarbe.transactions.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.*;
import java.time.*;
import java.util.*;

@Service public class BillingService { private final CustomerRepository customers; private final CustomerProductRepository customerProducts; private final TransactionRepository transactions; private final BalanceRepository balances; private final PricingService pricing; private final BillRepository bills; private final BillingAuditRepository audits; private final List<BillingCalculationStrategy> strategies;
 public BillingService(CustomerRepository c,CustomerProductRepository cp,TransactionRepository t,BalanceRepository b,PricingService p,BillRepository br,BillingAuditRepository a,List<BillingCalculationStrategy>s){customers=c;customerProducts=cp;transactions=t;balances=b;pricing=p;bills=br;audits=a;strategies=s;}
 @Transactional public Bill calculate(String customerId,int month,int year,String correlationId){if(month<1||month>12||year<2000)throw new ApiException(HttpStatus.BAD_REQUEST,"INVALID_BILL_PERIOD","Month must be 1-12 and year valid");Customer c=customers.findById(customerId).filter(x->"ACTIVE".equals(x.status)).orElseThrow(()->new ApiException(HttpStatus.NOT_FOUND,"INVALID_CUSTOMER","Active customer not found"));LocalDate from=LocalDate.of(year,month,1),to=from.withDayOfMonth(from.lengthOfMonth());CustomerProduct cp=customerProducts.findByCustomerId(customerId).stream().filter(x->x.activeOn(from)).findFirst().orElseThrow(()->new ApiException(HttpStatus.BAD_REQUEST,"NO_ACTIVE_PRODUCT","No active product/account for bill period"));if(bills.existsByCustomerIdAndAccountNumberAndBillMonthAndBillYear(customerId,cp.accountNumber,month,year))throw new ApiException(HttpStatus.CONFLICT,"DUPLICATE_BILL","Bill already generated for the period");audit(correlationId,null,"CALCULATION_STARTED","Started");List<BankTransaction> all=transactions.inPeriod(customerId,from,to);List<AccountBalanceSummary> bal=balances.inPeriod(customerId,cp.accountNumber,from,to);Bill bill=new Bill();bill.customerId=customerId;bill.accountNumber=cp.accountNumber;bill.billMonth=month;bill.billYear=year;bill.billStartDate=from;bill.billEndDate=to;bill.correlationId=correlationId;bill.billStatus="COMPLETED";bill.generatedAt=Instant.now();bill.totalBillAmount=BigDecimal.ZERO;
  Set<String> types=new HashSet<>();all.forEach(t->types.add(t.transactionType));types.add("MAB");for(String type:types){List<BillingRule> rules=pricing.active(cp.productCode,type,to);List<BankTransaction> relevant=all.stream().filter(t->t.transactionType.equals(type)).toList();for(BillingRule rule:rules){if(!"MAB".equals(type)&&rule.channel!=null&&!rule.channel.isBlank())relevant=relevant.stream().filter(t->rule.channel.equals(t.channel)).toList();BillingCalculationStrategy strategy=strategies.stream().filter(s->s.supports(rule.ruleType)).findFirst().orElseThrow(()->new ApiException(HttpStatus.BAD_REQUEST,"UNKNOWN_RULE_TYPE","Unsupported rule type"));Calculation result=strategy.calculate(rule,relevant,bal);if(result.amount().signum()==0)continue;BillLineItem li=new BillLineItem();li.bill=bill;li.productCode=cp.productCode;li.transactionType=type;li.description=type+" charges";li.ruleId=rule.id;li.ruleVersion=rule.version;li.quantity=result.quantity();li.calculatedAmount=result.amount().setScale(2,RoundingMode.HALF_UP);li.calculationDetails=result.details();bill.lineItems.add(li);bill.totalBillAmount=bill.totalBillAmount.add(li.calculatedAmount);audit(correlationId,null,"RULE_APPLIED",li.description+": "+li.calculatedAmount);}}
  bills.save(bill);audit(correlationId,bill.id,"CALCULATION_COMPLETED","Total="+bill.totalBillAmount);return bill; }
 private void audit(String cid,Long id,String event,String message){BillingAudit a=new BillingAudit();a.correlationId=cid;a.billId=id;a.eventType=event;a.serviceName="billing-service";a.status="SUCCESS";a.message=message;audits.save(a);}
 public Bill get(Long id){return bills.findById(id).orElseThrow(()->new ApiException(HttpStatus.NOT_FOUND,"BILL_NOT_FOUND","Bill not found"));} public Bill find(String c,int m,int y){return bills.findByCustomerIdAndBillMonthAndBillYear(c,m,y).orElseThrow(()->new ApiException(HttpStatus.NOT_FOUND,"BILL_NOT_FOUND","Bill not found"));}}
