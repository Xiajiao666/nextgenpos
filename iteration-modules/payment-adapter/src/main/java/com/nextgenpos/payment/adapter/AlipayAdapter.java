package com.nextgenpos.payment.adapter;

import com.nextgenpos.payment.model.PayChannel;
import com.nextgenpos.payment.model.PayNotify;
import com.nextgenpos.payment.model.PayRequest;
import com.nextgenpos.payment.model.PayResult;
import org.springframework.stereotype.Component;

import java.math.RoundingMode;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * 支付宝 Adapter（沙箱）。
 * 演示用本地沙箱模拟器代替真实 SDK：金额按支付宝规则"元 + 两位小数"格式化，
 * 返回收银台跳转地址；真实环境应调用 AlipayClient.pageExecute 并做 RSA2 验签。
 */
@Component
public class AlipayAdapter implements PaymentTarget {

    public static final String SANDBOX_SIGN = "alipay-sandbox-ok";

    @Override
    public PayChannel channel() {
        return PayChannel.ALIPAY;
    }

    @Override
    public PayResult pay(PayRequest request) {
        String tradeNo = sandboxTradeNo();
        String amount = request.amount().setScale(2, RoundingMode.HALF_UP).toPlainString();
        String action = "/alipay-sim.html?payNo=" + enc(request.outTradeNo())
                + "&tradeNo=" + enc(tradeNo)
                + "&amount=" + enc(amount);
        return PayResult.pending(request.outTradeNo(), tradeNo, action);
    }

    @Override
    public boolean verifyNotify(PayNotify notify) {
        return notify.tradeNo() != null && SANDBOX_SIGN.equals(notify.sign());
    }

    private String sandboxTradeNo() {
        return "20261207220014" + String.format("%010d",
                Math.abs(System.currentTimeMillis() % 10_000_000_000L));
    }

    private String enc(String value) {
        return URLEncoder.encode(value == null ? "" : value, StandardCharsets.UTF_8);
    }
}
