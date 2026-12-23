package com.nextgenpos.payment;

import com.nextgenpos.payment.adapter.WechatPayAdapter;
import com.nextgenpos.payment.model.PayChannel;
import com.nextgenpos.payment.model.PayNotify;
import com.nextgenpos.payment.model.PayRequest;
import com.nextgenpos.payment.model.PayResult;
import com.nextgenpos.payment.model.PayScene;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class WechatPayAdapterTest {

    private final WechatPayAdapter adapter = new WechatPayAdapter();

    @Test
    void pay_shouldConvertAmountToFen() {
        PayResult result = adapter.pay(new PayRequest(
                "PAY002", new BigDecimal("128.00"), "商品订单", PayScene.NATIVE));

        assertThat(result.action()).contains("amountFen=12800");
        assertThat(result.tradeNo()).startsWith("WX");
    }

    @Test
    void verifyNotify_withV3Sign_shouldReturnTrue() {
        PayNotify notify = new PayNotify(PayChannel.WECHAT,
                "PAY002", "WX001", WechatPayAdapter.V3_SIGN, LocalDateTime.now());

        assertThat(adapter.verifyNotify(notify)).isTrue();
    }
}
