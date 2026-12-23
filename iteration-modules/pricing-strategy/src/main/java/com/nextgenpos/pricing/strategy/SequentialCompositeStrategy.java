package com.nextgenpos.pricing.strategy;

import com.nextgenpos.pricing.model.PricingContext;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
public class SequentialCompositeStrategy extends CompositePricingStrategy {

    public SequentialCompositeStrategy(FixedDiscountStrategy discount, FullReductionStrategy reduction) {
        super(List.of(discount, reduction));
    }

    @Override
    public String code() {
        return "DISCOUNT_THEN_REDUCTION";
    }

    @Override
    public String name() {
        return "组合策略（折上折）";
    }

    @Override
    public BigDecimal apply(BigDecimal amount, PricingContext context) {
        BigDecimal result = amount;
        for (PricingStrategy child : availableChildren(context)) {
            result = child.apply(result, context);
        }
        return money(result);
    }
}
