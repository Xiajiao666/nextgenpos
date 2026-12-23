package com.nextgenpos.payment.web.dto;

import com.nextgenpos.payment.domain.OrderStatus;
import com.nextgenpos.payment.domain.SaleOrder;

import java.math.BigDecimal;

public record OrderDto(
        Long id,
        String orderNo,
        BigDecimal amount,
        String subject,
        OrderStatus status) {

    public static OrderDto from(SaleOrder order) {
        return new OrderDto(order.getId(), order.getOrderNo(), order.getAmount(),
                order.getSubject(), order.getStatus());
    }
}
