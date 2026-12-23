package com.nextgenpos.payment.model;

public record PayResult(
        String outTradeNo,
        String tradeNo,
        PayStatus status,
        String action) {

    public static PayResult pending(String outTradeNo, String tradeNo, String action) {
        return new PayResult(outTradeNo, tradeNo, PayStatus.PAYING, action);
    }

    public static PayResult success(String outTradeNo, String tradeNo) {
        return new PayResult(outTradeNo, tradeNo, PayStatus.SUCCESS, null);
    }

    public static PayResult failed(String outTradeNo, String reason) {
        return new PayResult(outTradeNo, null, PayStatus.FAILED, reason);
    }
}
