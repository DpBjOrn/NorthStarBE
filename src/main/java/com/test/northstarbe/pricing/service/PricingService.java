package com.test.northstarbe.pricing.service;

import com.test.northstarbe.pricing.entity.BillingRule;
import com.test.northstarbe.pricing.entity.BillingRuleSlab;
import com.test.northstarbe.pricing.repository.BillingRuleRepository;
import com.test.northstarbe.shared.ApiException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import java.time.*;
import java.util.*;

@Service public class PricingService { private final BillingRuleRepository repo; public PricingService(BillingRuleRepository r){repo=r;} public List<BillingRule> active(String product,String type,LocalDate date){return repo.findByProductCodeAndTransactionType(product,type).stream().filter(r->r.activeOn(date)).toList();} public BillingRule save(BillingRule r){validate(r);return repo.save(r);} public BillingRule createVersion(Long id,BillingRule incoming){BillingRule old=repo.findById(id).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND,"BILLING_RULE_NOT_FOUND","Billing rule not found"));old.effectiveTo=incoming.effectiveFrom.minusDays(1);repo.save(old);incoming.id=null;incoming.version=old.version+1;return save(incoming);} private void validate(BillingRule r){if(r.effectiveFrom==null)throw new ApiException(HttpStatus.BAD_REQUEST,"INVALID_RULE","Effective-from is required"); for(BillingRuleSlab s:r.slabs){if(s.amountFrom==null||s.amountTo!=null&&s.amountFrom.compareTo(s.amountTo)>0)throw new ApiException(HttpStatus.BAD_REQUEST,"INVALID_SLAB","Invalid slab range");s.rule=r;} for(int i=0;i<r.slabs.size();i++)for(int j=i+1;j<r.slabs.size();j++)if(overlap(r.slabs.get(i),r.slabs.get(j)))throw new ApiException(HttpStatus.BAD_REQUEST,"OVERLAPPING_SLAB","Rule slabs must not overlap");} private boolean overlap(BillingRuleSlab a,BillingRuleSlab b){return (a.amountTo==null||b.amountFrom.compareTo(a.amountTo)<=0)&&(b.amountTo==null||a.amountFrom.compareTo(b.amountTo)<=0);}}
