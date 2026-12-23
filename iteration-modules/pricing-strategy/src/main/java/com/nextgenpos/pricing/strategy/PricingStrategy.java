package com.nextgenpos.pricing.strategy;

import com.nextgenpos.pricing.model.PricingContext;

import java.math.BigDecimal;
import java.math.RoundingMode;

public interface PricingStrategy {

    String code();

    String name();

    boolean supports(PricingContext context);

    BigDecimal apply(BigDecimal amount, PricingContext context);

    default BigDecimal money(BigDecimal value) {
        return value.setScale(2, RoundingMode.HALF_UP);
    }
}
