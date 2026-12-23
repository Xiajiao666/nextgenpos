package com.nextgenpos.pricing;

import com.nextgenpos.pricing.model.PricingContext;
import com.nextgenpos.pricing.strategy.BestPriceCompositeStrategy;
import com.nextgenpos.pricing.strategy.FixedDiscountStrategy;
import com.nextgenpos.pricing.strategy.FullReductionStrategy;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class BestPriceCompositeStrategyTest {

    private final BestPriceCompositeStrategy strategy = new BestPriceCompositeStrategy(
            new FixedDiscountStrategy(), new FullReductionStrategy());

    @Test
    void apply_shouldChooseLowestPrice() {
        PricingContext context = context(LocalDate.of(2026, 12, 17));

        assertThat(strategy.apply(new BigDecimal("1200.00"), context)).isEqualByComparingTo("1000.00");
    }

    @Test
    void apply_withExpiredReduction_shouldUseDiscountOnly() {
        PricingContext context = context(LocalDate.of(2027, 1, 1));

        assertThat(strategy.supports(context)).isTrue();
        assertThat(strategy.apply(new BigDecimal("1200.00"), context)).isEqualByComparingTo("1080.00");
    }

    private PricingContext context(LocalDate date) {
        return new PricingContext("SO1", new BigDecimal("1200.00"), date);
    }
}
