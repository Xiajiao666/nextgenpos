package com.nextgenpos.pricing.model;

import com.nextgenpos.pricing.domain.PricingRecord;
import com.nextgenpos.pricing.domain.SaleOrder;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

public record PricingResult(
        Long id,
        String orderNo,
        BigDecimal originalAmount,
        String strategyCode,
        String strategyName,
        BigDecimal discountAmount,
        BigDecimal finalAmount,
        BigDecimal paidAmount,
        LocalDateTime createdAt) {

    public static PricingResult preview(SaleOrder order, String code, String name, BigDecimal finalAmount) {
        BigDecimal original = money(order.getAmount());
        BigDecimal fin = money(finalAmount);
        return new PricingResult(null, order.getOrderNo(), original, code, name,
                money(original.subtract(fin)), fin, fin, null);
    }

    public static PricingResult from(PricingRecord record) {
        return new PricingResult(record.getId(), record.getOrderNo(), record.getOriginalAmount(),
                record.getStrategyCode(), record.getStrategyName(), record.getDiscountAmount(),
                record.getFinalAmount(), record.getPaidAmount(), record.getCreatedAt());
    }

    private static BigDecimal money(BigDecimal value) {
        return value.setScale(2, RoundingMode.HALF_UP);
    }
}
