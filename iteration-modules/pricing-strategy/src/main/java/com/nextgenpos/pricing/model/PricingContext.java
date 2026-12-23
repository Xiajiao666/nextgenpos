package com.nextgenpos.pricing.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public record PricingContext(
        String orderNo,
        BigDecimal originalAmount,
        LocalDate currentDate) {
}
