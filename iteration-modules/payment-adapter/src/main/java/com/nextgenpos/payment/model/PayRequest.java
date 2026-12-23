package com.nextgenpos.payment.model;

import java.math.BigDecimal;

public record PayRequest(
        String outTradeNo,
        BigDecimal amount,
        String subject,
        PayScene scene) {
}
