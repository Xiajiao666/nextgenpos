package com.nextgenpos.pricing.strategy;

import com.nextgenpos.pricing.model.PricingContext;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class FixedDiscountStrategy implements PricingStrategy {

    private static final BigDecimal RATE = new BigDecimal("0.90");

    @Override
    public String code() {
        return "FIXED_DISCOUNT";
    }

    @Override
    public String name() {
        return "固定折扣（9折）";
    }

    @Override
    public boolean supports(PricingContext context) {
        return true;
    }

    @Override
    public BigDecimal apply(BigDecimal amount, PricingContext context) {
        return money(amount.multiply(RATE));
    }
}
