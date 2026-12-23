package com.nextgenpos.payment.adapter;

import com.nextgenpos.payment.model.PayChannel;
import com.nextgenpos.payment.model.PayNotify;
import com.nextgenpos.payment.model.PayRequest;
import com.nextgenpos.payment.model.PayResult;

/**
 * Target：业务层唯一依赖的支付抽象。
 * 各渠道差异由 Adapter 吸收，业务层不感知 SDK。
 */
public interface PaymentTarget {

    PayChannel channel();

    PayResult pay(PayRequest request);

    boolean verifyNotify(PayNotify notify);
}
