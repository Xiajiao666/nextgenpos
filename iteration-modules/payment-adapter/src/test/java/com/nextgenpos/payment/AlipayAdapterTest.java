package com.nextgenpos.payment;

import com.nextgenpos.payment.adapter.AlipayAdapter;
import com.nextgenpos.payment.model.PayChannel;
import com.nextgenpos.payment.model.PayNotify;
import com.nextgenpos.payment.model.PayRequest;
import com.nextgenpos.payment.model.PayResult;
import com.nextgenpos.payment.model.PayScene;
import com.nextgenpos.payment.model.PayStatus;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class AlipayAdapterTest {

    private final AlipayAdapter adapter = new AlipayAdapter();

    @Test
    void pay_shouldFormatAmountInYuanAndReturnCashierAction() {
        PayResult result = adapter.pay(new PayRequest(
                "PAY001", new BigDecimal("128.00"), "商品订单", PayScene.NATIVE));

        assertThat(result.status()).isEqualTo(PayStatus.PAYING);
        assertThat(result.tradeNo()).isNotBlank();
        assertThat(result.action())
                .contains("/alipay-sim.html")
                .contains("amount=128.00")
                .contains("tradeNo=");
    }

    @Test
    void verifyNotify_withInvalidSign_shouldReturnFalse() {
        PayNotify notify = new PayNotify(PayChannel.ALIPAY,
                "PAY001", "202612072200140001", "bad-sign", LocalDateTime.now());

        assertThat(adapter.verifyNotify(notify)).isFalse();
    }

    @Test
    void verifyNotify_withSandboxSign_shouldReturnTrue() {
        PayNotify notify = new PayNotify(PayChannel.ALIPAY,
                "PAY001", "202612072200140001", AlipayAdapter.SANDBOX_SIGN, LocalDateTime.now());

        assertThat(adapter.verifyNotify(notify)).isTrue();
    }
}
