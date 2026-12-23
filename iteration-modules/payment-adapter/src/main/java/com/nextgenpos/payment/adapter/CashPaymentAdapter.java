package com.nextgenpos.payment.adapter;

import com.nextgenpos.payment.model.PayChannel;
import com.nextgenpos.payment.model.PayNotify;
import com.nextgenpos.payment.model.PayRequest;
import com.nextgenpos.payment.model.PayResult;
import org.springframework.stereotype.Component;

/**
 * 现金 Adapter：没有第三方 SDK（Adaptee），仍然实现统一 Target，
 * 让"支付方式"在业务层保持同构。
 */
@Component
public class CashPaymentAdapter implements PaymentTarget {

    @Override
    public PayChannel channel() {
        return PayChannel.CASH;
    }

    @Override
    public PayResult pay(PayRequest request) {
        return PayResult.success(request.outTradeNo(), "CASH-" + request.outTradeNo());
    }

    @Override
    public boolean verifyNotify(PayNotify notify) {
        // 现金没有外部回调
        return true;
    }
}
