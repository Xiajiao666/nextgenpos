package com.nextgenpos.pricing.domain;

import com.nextgenpos.pricing.model.PricingResult;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "pricing_record")
public class PricingRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "order_no", nullable = false, length = 32)
    private String orderNo;

    @Column(name = "original_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal originalAmount;

    @Column(name = "strategy_code", nullable = false, length = 40)
    private String strategyCode;

    @Column(name = "strategy_name", nullable = false, length = 80)
    private String strategyName;

    @Column(name = "discount_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal discountAmount;

    @Column(name = "final_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal finalAmount;

    @Column(name = "paid_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal paidAmount;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    protected PricingRecord() {
    }

    public static PricingRecord from(PricingResult result) {
        PricingRecord record = new PricingRecord();
        record.orderNo = result.orderNo();
        record.originalAmount = result.originalAmount();
        record.strategyCode = result.strategyCode();
        record.strategyName = result.strategyName();
        record.discountAmount = result.discountAmount();
        record.finalAmount = result.finalAmount();
        record.paidAmount = result.paidAmount();
        record.createdAt = LocalDateTime.now();
        return record;
    }

    public Long getId() { return id; }
    public String getOrderNo() { return orderNo; }
    public BigDecimal getOriginalAmount() { return originalAmount; }
    public String getStrategyCode() { return strategyCode; }
    public String getStrategyName() { return strategyName; }
    public BigDecimal getDiscountAmount() { return discountAmount; }
    public BigDecimal getFinalAmount() { return finalAmount; }
    public BigDecimal getPaidAmount() { return paidAmount; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
