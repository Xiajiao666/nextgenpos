package com.nextgenpos.pricing;

import com.nextgenpos.pricing.model.PricingContext;
import com.nextgenpos.pricing.strategy.FullReductionStrategy;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class FullReductionStrategyTest {

    private final FullReductionStrategy strategy = new FullReductionStrategy();

    @Test
    void apply_inPeriodAndOverThreshold_shouldReduce200() {
        PricingContext context = context("1200.00", LocalDate.of(2026, 12, 17));

        assertThat(strategy.apply(new BigDecimal("1200.00"), context)).isEqualByComparingTo("1000.00");
    }

    @Test
    void supports_expired_shouldReturnFalse() {
        PricingContext context = context("1200.00", LocalDate.of(2027, 1, 1));

        assertThat(strategy.supports(context)).isFalse();
        assertThat(strategy.apply(new BigDecimal("1200.00"), context)).isEqualByComparingTo("1200.00");
    }

    @Test
    void apply_belowThreshold_shouldKeepOriginalAmount() {
        PricingContext context = context("900.00", LocalDate.of(2026, 12, 17));

        assertThat(strategy.supports(context)).isFalse();
        assertThat(strategy.apply(new BigDecimal("900.00"), context)).isEqualByComparingTo("900.00");
    }

    private PricingContext context(String amount, LocalDate date) {
        return new PricingContext("SO1", new BigDecimal(amount), date);
    }
}
