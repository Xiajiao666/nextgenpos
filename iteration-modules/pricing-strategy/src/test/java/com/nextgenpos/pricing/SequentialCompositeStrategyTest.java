package com.nextgenpos.pricing;

import com.nextgenpos.pricing.model.PricingContext;
import com.nextgenpos.pricing.strategy.FixedDiscountStrategy;
import com.nextgenpos.pricing.strategy.FullReductionStrategy;
import com.nextgenpos.pricing.strategy.SequentialCompositeStrategy;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class SequentialCompositeStrategyTest {

    private final SequentialCompositeStrategy strategy = new SequentialCompositeStrategy(
            new FixedDiscountStrategy(), new FullReductionStrategy());

    @Test
    void apply_shouldDiscountThenReduce() {
        PricingContext context = context(LocalDate.of(2026, 12, 17));

        assertThat(strategy.apply(new BigDecimal("1200.00"), context)).isEqualByComparingTo("880.00");
    }

    @Test
    void apply_withExpiredReduction_shouldOnlyDiscount() {
        PricingContext context = context(LocalDate.of(2027, 1, 1));

        assertThat(strategy.apply(new BigDecimal("1200.00"), context)).isEqualByComparingTo("1080.00");
    }

    private PricingContext context(LocalDate date) {
        return new PricingContext("SO1", new BigDecimal("1200.00"), date);
    }
}
