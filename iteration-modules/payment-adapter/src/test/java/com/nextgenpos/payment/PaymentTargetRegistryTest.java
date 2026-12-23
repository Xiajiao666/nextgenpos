package com.nextgenpos.payment;

import com.nextgenpos.payment.adapter.AlipayAdapter;
import com.nextgenpos.payment.adapter.CashPaymentAdapter;
import com.nextgenpos.payment.adapter.PaymentTargetRegistry;
import com.nextgenpos.payment.adapter.WechatPayAdapter;
import com.nextgenpos.payment.exception.BusinessException;
import com.nextgenpos.payment.model.PayChannel;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PaymentTargetRegistryTest {

    @Test
    void get_shouldReturnAdapterByChannel() {
        PaymentTargetRegistry registry = new PaymentTargetRegistry(List.of(
                new CashPaymentAdapter(), new AlipayAdapter(), new WechatPayAdapter()));

        assertThat(registry.get(PayChannel.ALIPAY)).isInstanceOf(AlipayAdapter.class);
        assertThat(registry.get(PayChannel.WECHAT)).isInstanceOf(WechatPayAdapter.class);
        assertThat(registry.size()).isEqualTo(3);
    }

    @Test
    void get_unknownChannel_shouldThrow() {
        PaymentTargetRegistry registry = new PaymentTargetRegistry(
                List.of(new CashPaymentAdapter()));

        assertThatThrownBy(() -> registry.get(PayChannel.DIGITAL_RMB))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("不支持的支付方式");
    }
}
