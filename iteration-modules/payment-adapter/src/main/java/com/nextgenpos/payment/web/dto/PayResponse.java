package com.nextgenpos.payment.web.dto;

import com.nextgenpos.payment.domain.PaymentRecord;
import com.nextgenpos.payment.model.PayChannel;
import com.nextgenpos.payment.model.PayStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PayResponse(
        String payNo,
        PayChannel channel,
        BigDecimal amount,
        PayStatus status,
        String tradeNo,
        String action,
        LocalDateTime paidAt) {

    public static PayResponse from(PaymentRecord record, String action) {
        return new PayResponse(
                record.getPayNo(),
                record.getChannel(),
                record.getAmount(),
                record.getStatus(),
                record.getTradeNo(),
                action,
                record.getPaidAt());
    }
}
