package com.nextgenpos.pricing.strategy;

import com.nextgenpos.pricing.model.PricingContext;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;

@Component
public class FullReductionStrategy implements PricingStrategy {

    private static final LocalDate START = LocalDate.of(2026, 12, 1);
    private static final LocalDate END = LocalDate.of(2026, 12, 31);
    private static final BigDecimal THRESHOLD = new BigDecimal("1000.00");
    private static final BigDecimal REDUCTION = new BigDecimal("200.00");

    @Override
    public String code() {
        return "FULL_REDUCTION";
    }

    @Override
    public String name() {
        return "节假日满减（满1000减200）";
    }

    @Override
    public boolean supports(PricingContext context) {
        LocalDate date = context.currentDate();
        return !date.isBefore(START) && !date.isAfter(END)
                && context.originalAmount().compareTo(THRESHOLD) >= 0;
    }

    @Override
    public BigDecimal apply(BigDecimal amount, PricingContext context) {
        if (!supports(context) || amount.compareTo(THRESHOLD) < 0) {
            return money(amount);
        }
        return money(amount.subtract(REDUCTION).max(BigDecimal.ZERO));
    }
}
