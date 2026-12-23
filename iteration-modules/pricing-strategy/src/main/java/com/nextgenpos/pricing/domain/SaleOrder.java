package com.nextgenpos.pricing.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;

@Entity
@Table(name = "sale_order")
public class SaleOrder {

    @Id
    private Long id;

    @Column(name = "order_no", nullable = false, length = 32)
    private String orderNo;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    @Column(nullable = false, length = 128)
    private String subject;

    protected SaleOrder() {
    }

    public SaleOrder(Long id, String orderNo, BigDecimal amount, String subject) {
        this.id = id;
        this.orderNo = orderNo;
        this.amount = amount;
        this.subject = subject;
    }

    public Long getId() {
        return id;
    }

    public String getOrderNo() {
        return orderNo;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getSubject() {
        return subject;
    }
}
