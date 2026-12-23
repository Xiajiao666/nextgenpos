package com.nextgenpos.pricing.strategy;

import com.nextgenpos.pricing.model.PricingContext;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
public class BestPriceCompositeStrategy extends CompositePricingStrategy {

    public BestPriceCompositeStrategy(FixedDiscountStrategy discount, FullReductionStrategy reduction) {
        super(List.of(discount, reduction));
    }

    @Override
    public String code() {
        return "BEST_PRICE";
    }

    @Override
    public String name() {
        return "组合策略（二选一最优惠）";
    }

    @Override
    public BigDecimal apply(BigDecimal amount, PricingContext context) {
        return availableChildren(context).stream()
                .map(child -> child.apply(amount, context))
                .min(BigDecimal::compareTo)
                .orElseGet(() -> money(amount));
    }
}
