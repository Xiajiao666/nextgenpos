package com.nextgenpos.payment.adapter;

import com.nextgenpos.payment.model.PayChannel;
import com.nextgenpos.payment.model.PayNotify;
import com.nextgenpos.payment.model.PayRequest;
import com.nextgenpos.payment.model.PayResult;
import org.springframework.stereotype.Component;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * 微信支付 Adapter。
 * 微信 v3 金额单位为"分"，这里用 movePointRight(2) 转换；
 * 由于微信不提供沙箱，本 Demo 用本地页面模拟扫码（code_url）流程，不做真实交易。
 */
@Component
public class WechatPayAdapter implements PaymentTarget {

    public static final String V3_SIGN = "wechat-v3-ok";

    @Override
    public PayChannel channel() {
        return PayChannel.WECHAT;
    }

    @Override
    public PayResult pay(PayRequest request) {
        String tradeNo = "WX" + System.currentTimeMillis();
        int fen = request.amount().movePointRight(2).intValueExact();
        String action = "/wx-sim.html?payNo=" + enc(request.outTradeNo())
                + "&tradeNo=" + enc(tradeNo)
                + "&amountFen=" + fen;
        return PayResult.pending(request.outTradeNo(), tradeNo, action);
    }

    @Override
    public boolean verifyNotify(PayNotify notify) {
        return notify.tradeNo() != null && V3_SIGN.equals(notify.sign());
    }

    private String enc(String value) {
        return URLEncoder.encode(value == null ? "" : value, StandardCharsets.UTF_8);
    }
}
