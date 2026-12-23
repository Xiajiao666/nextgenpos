package com.nextgenpos.payment.domain;

import com.nextgenpos.payment.model.PayChannel;
import com.nextgenpos.payment.model.PayStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.concurrent.atomic.AtomicInteger;

@Entity
@Table(name = "payment_record", uniqueConstraints = {
        @UniqueConstraint(name = "uk_pay_no", columnNames = "pay_no"),
        @UniqueConstraint(name = "uk_channel_trade", columnNames = {"channel", "trade_no"})
})
public class PaymentRecord {

    private static final AtomicInteger SEQ = new AtomicInteger(1000);

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "pay_no", nullable = false, length = 32)
    private String payNo;

    @Column(name = "order_id", nullable = false)
    private Long orderId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private PayChannel channel;

    @Column(name = "trade_no", length = 64)
    private String tradeNo;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private PayStatus status;

    @Column(name = "paid_at")
    private LocalDateTime paidAt;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    protected PaymentRecord() {
    }

    public static PaymentRecord create(SaleOrder order, PayChannel channel) {
        PaymentRecord record = new PaymentRecord();
        record.payNo = "PAY" + System.currentTimeMillis()
                + String.format("%03d", SEQ.incrementAndGet() % 1000);
        record.orderId = order.getId();
        record.channel = channel;
        record.amount = order.getAmount();
        record.status = PayStatus.CREATED;
        record.createdAt = LocalDateTime.now();
        return record;
    }

    public void markPaying(String tradeNo) {
        this.tradeNo = tradeNo;
        this.status = PayStatus.PAYING;
    }

    public void markSuccess(String tradeNo, LocalDateTime paidAt) {
        this.tradeNo = tradeNo;
        this.status = PayStatus.SUCCESS;
        this.paidAt = paidAt == null ? LocalDateTime.now() : paidAt;
    }

    public Long getId() {
        return id;
    }

    public String getPayNo() {
        return payNo;
    }

    public Long getOrderId() {
        return orderId;
    }

    public PayChannel getChannel() {
        return channel;
    }

    public String getTradeNo() {
        return tradeNo;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public PayStatus getStatus() {
        return status;
    }

    public LocalDateTime getPaidAt() {
        return paidAt;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
