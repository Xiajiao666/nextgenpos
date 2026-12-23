package com.nextgenpos.payment.model;

import java.time.LocalDateTime;

public record PayNotify(
        PayChannel channel,
        String outTradeNo,
        String tradeNo,
        String sign,
        LocalDateTime paidAt) {
}
