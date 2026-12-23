package com.nextgenpos.payment;

import com.nextgenpos.payment.adapter.PaymentTarget;
import com.nextgenpos.payment.adapter.PaymentTargetRegistry;
import com.nextgenpos.payment.domain.OrderStatus;
import com.nextgenpos.payment.domain.PaymentRecord;
import com.nextgenpos.payment.domain.PaymentRecordRepository;
import com.nextgenpos.payment.domain.SaleOrder;
import com.nextgenpos.payment.domain.SaleOrderRepository;
import com.nextgenpos.payment.exception.BusinessException;
import com.nextgenpos.payment.model.PayChannel;
import com.nextgenpos.payment.model.PayRequest;
import com.nextgenpos.payment.model.PayResult;
import com.nextgenpos.payment.model.PayStatus;
import com.nextgenpos.payment.service.PaymentService;
import com.nextgenpos.payment.web.dto.PayResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PaymentServiceTest {

    @Mock
    private SaleOrderRepository orderRepository;

    @Mock
    private PaymentRecordRepository recordRepository;

    @Mock
    private PaymentTargetRegistry registry;

    @Mock
    private PaymentTarget alipay;

    @Mock
    private PaymentTarget cash;

    @InjectMocks
    private PaymentService service;

    private SaleOrder payableOrder() {
        return new SaleOrder(10L, "SO20261207001", new BigDecimal("128.00"),
                "NextGenPos 商品订单", OrderStatus.CREATED);
    }

    @Test
    void createPayment_alipay_shouldDelegateToAdapter() {
        when(orderRepository.findById(10L)).thenReturn(Optional.of(payableOrder()));
        when(registry.get(PayChannel.ALIPAY)).thenReturn(alipay);
        when(recordRepository.findByOrderIdAndChannelAndStatusIn(
                eq(10L), eq(PayChannel.ALIPAY), anyList())).thenReturn(Optional.empty());
        when(recordRepository.save(any(PaymentRecord.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        when(alipay.pay(any(PayRequest.class)))
                .thenReturn(PayResult.pending("PAY-X", "ALI-1", "/alipay-sim.html"));

        PayResponse response = service.createPayment(10L, PayChannel.ALIPAY);

        assertThat(response.payNo()).startsWith("PAY");
        assertThat(response.status()).isEqualTo(PayStatus.PAYING);
        verify(alipay).pay(argThat(req ->
                req.amount().compareTo(new BigDecimal("128.00")) == 0));
    }

    @Test
    void createPayment_cash_shouldMarkSuccess() {
        SaleOrder order = payableOrder();
        when(orderRepository.findById(10L)).thenReturn(Optional.of(order));
        when(registry.get(PayChannel.CASH)).thenReturn(cash);
        when(recordRepository.findByOrderIdAndChannelAndStatusIn(
                eq(10L), eq(PayChannel.CASH), anyList())).thenReturn(Optional.empty());
        when(recordRepository.save(any(PaymentRecord.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        when(cash.pay(any(PayRequest.class)))
                .thenReturn(PayResult.success("PAY-Y", "CASH-PAY-Y"));

        PayResponse response = service.createPayment(10L, PayChannel.CASH);

        assertThat(response.status()).isEqualTo(PayStatus.SUCCESS);
        assertThat(order.getStatus()).isEqualTo(OrderStatus.PAID);
        verify(orderRepository).save(order);
    }

    @Test
    void unsupportedChannel_shouldThrowWithoutWrite() {
        when(orderRepository.findById(10L)).thenReturn(Optional.of(payableOrder()));
        when(registry.get(PayChannel.DIGITAL_RMB))
                .thenThrow(new BusinessException("不支持的支付方式"));

        assertThatThrownBy(() -> service.createPayment(10L, PayChannel.DIGITAL_RMB))
                .isInstanceOf(BusinessException.class);
        verifyNoInteractions(recordRepository);
    }
}
