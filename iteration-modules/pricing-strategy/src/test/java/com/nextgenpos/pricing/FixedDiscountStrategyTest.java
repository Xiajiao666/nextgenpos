package com.nextgenpos.pricing;

import com.nextgenpos.pricing.model.PricingContext;
import com.nextgenpos.pricing.strategy.FixedDiscountStrategy;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class FixedDiscountStrategyTest {

    @Test
    void apply_shouldReturnNinetyPercent() {
        PricingContext context = new PricingContext("SO1", new BigDecimal("1200.00"), LocalDate.now());

        BigDecimal result = new FixedDiscountStrategy().apply(new BigDecimal("1200.00"), context);

        assertThat(result).isEqualByComparingTo("1080.00");
    }
}
