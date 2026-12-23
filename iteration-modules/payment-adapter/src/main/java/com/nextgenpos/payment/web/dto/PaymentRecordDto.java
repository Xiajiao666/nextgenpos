package com.nextgenpos.payment.web.dto;

import com.nextgenpos.payment.domain.PaymentRecord;
import com.nextgenpos.payment.model.PayChannel;
import com.nextgenpos.payment.model.PayStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PaymentRecordDto(
        Long id,
        String payNo,
        Long orderId,
        PayChannel channel,
        String tradeNo,
        BigDecimal amount,
        PayStatus status,
        LocalDateTime paidAt,
        LocalDateTime createdAt) {

    public static PaymentRecordDto from(PaymentRecord record) {
        return new PaymentRecordDto(
                record.getId(),
                record.getPayNo(),
                record.getOrderId(),
                record.getChannel(),
                record.getTradeNo(),
                record.getAmount(),
                record.getStatus(),
                record.getPaidAt(),
                record.getCreatedAt());
    }
}
