package com.nextgenpos.payment;

import com.nextgenpos.payment.domain.OrderStatus;
import com.nextgenpos.payment.domain.PaymentRecord;
import com.nextgenpos.payment.domain.PaymentRecordRepository;
import com.nextgenpos.payment.domain.SaleOrderRepository;
import com.nextgenpos.payment.model.PayChannel;
import com.nextgenpos.payment.model.PayNotify;
import com.nextgenpos.payment.model.PayStatus;
import com.nextgenpos.payment.service.PaymentService;
import com.nextgenpos.payment.web.dto.PayResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
class PaymentIntegrationTest {

    @Autowired
    private PaymentService paymentService;

    @Autowired
    private SaleOrderRepository orderRepository;

    @Autowired
    private PaymentRecordRepository recordRepository;

    @Test
    void cashPayment_shouldMarkOrderPaid() {
        PayResponse response = paymentService.createPayment(10L, PayChannel.CASH);

        assertThat(response.status()).isEqualTo(PayStatus.SUCCESS);
        assertThat(orderRepository.findById(10L).orElseThrow().getStatus())
                .isEqualTo(OrderStatus.PAID);
        assertThat(recordRepository.findByPayNo(response.payNo())).isPresent();
    }

    @Test
    void duplicateCallback_isIdempotent() {
        PayResponse response = paymentService.createPayment(10L, PayChannel.ALIPAY);
        PayNotify notify = new PayNotify(PayChannel.ALIPAY,
                response.payNo(), response.tradeNo(), "alipay-sandbox-ok", LocalDateTime.now());

        paymentService.confirmPaid(notify);
        paymentService.confirmPaid(notify);

        PaymentRecord record = recordRepository.findByPayNo(response.payNo()).orElseThrow();
        assertThat(record.getStatus()).isEqualTo(PayStatus.SUCCESS);
        assertThat(orderRepository.findById(10L).orElseThrow().getStatus())
                .isEqualTo(OrderStatus.PAID);
        assertThat(recordRepository.findAllByOrderByCreatedAtDesc().stream()
                .filter(r -> r.getPayNo().equals(response.payNo())).count()).isEqualTo(1);
    }

    @Test
    void listPayments_shouldContainCreatedRecord() {
        PayResponse response = paymentService.createPayment(10L, PayChannel.WECHAT);

        assertThat(paymentService.list())
                .anyMatch(record -> record.getPayNo().equals(response.payNo()));
    }
}
