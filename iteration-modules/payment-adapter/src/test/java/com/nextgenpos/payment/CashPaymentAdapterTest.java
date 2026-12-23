package com.nextgenpos.payment;

import com.nextgenpos.payment.adapter.CashPaymentAdapter;
import com.nextgenpos.payment.model.PayRequest;
import com.nextgenpos.payment.model.PayResult;
import com.nextgenpos.payment.model.PayScene;
import com.nextgenpos.payment.model.PayStatus;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class CashPaymentAdapterTest {

    private final CashPaymentAdapter adapter = new CashPaymentAdapter();

    @Test
    void pay_shouldReturnSuccessImmediately() {
        PayResult result = adapter.pay(new PayRequest(
                "PAY003", new BigDecimal("1.00"), "商品订单", PayScene.NATIVE));

        assertThat(result.status()).isEqualTo(PayStatus.SUCCESS);
        assertThat(result.tradeNo()).isEqualTo("CASH-PAY003");
    }
}
