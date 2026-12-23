package com.nextgenpos.payment.service;

import com.nextgenpos.payment.adapter.PaymentTarget;
import com.nextgenpos.payment.adapter.PaymentTargetRegistry;
import com.nextgenpos.payment.domain.PaymentRecord;
import com.nextgenpos.payment.domain.PaymentRecordRepository;
import com.nextgenpos.payment.domain.SaleOrder;
import com.nextgenpos.payment.domain.SaleOrderRepository;
import com.nextgenpos.payment.exception.BusinessException;
import com.nextgenpos.payment.model.PayChannel;
import com.nextgenpos.payment.model.PayNotify;
import com.nextgenpos.payment.model.PayRequest;
import com.nextgenpos.payment.model.PayResult;
import com.nextgenpos.payment.model.PayScene;
import com.nextgenpos.payment.model.PayStatus;
import com.nextgenpos.payment.web.dto.PayResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class PaymentService {

    private final SaleOrderRepository orderRepository;
    private final PaymentRecordRepository recordRepository;
    private final PaymentTargetRegistry registry;

    public PaymentService(SaleOrderRepository orderRepository,
                          PaymentRecordRepository recordRepository,
                          PaymentTargetRegistry registry) {
        this.orderRepository = orderRepository;
        this.recordRepository = recordRepository;
        this.registry = registry;
    }

    @Transactional
    public PayResponse createPayment(Long orderId, PayChannel channel) {
        SaleOrder order = orderRepository.findById(orderId)
                .orElseThrow(() -> new BusinessException("订单不存在"));
        if (!order.canPay()) {
            throw new BusinessException("当前订单不可支付");
        }
        // 唯一分派点：先取 Target，渠道不支持时在写库前失败
        PaymentTarget target = registry.get(channel);

        PaymentRecord record = recordRepository
                .findByOrderIdAndChannelAndStatusIn(orderId, channel,
                        List.of(PayStatus.CREATED, PayStatus.PAYING))
                .orElseGet(() -> recordRepository.save(PaymentRecord.create(order, channel)));

        PayResult result = target.pay(new PayRequest(
                record.getPayNo(), record.getAmount(), order.getSubject(), PayScene.NATIVE));

        if (result.status() == PayStatus.SUCCESS) {
            record.markSuccess(result.tradeNo(), LocalDateTime.now());
            order.markPaid();
            orderRepository.save(order);
        } else {
            record.markPaying(result.tradeNo());
        }
        recordRepository.save(record);
        return PayResponse.from(record, result.action());
    }

    @Transactional
    public void confirmPaid(PayNotify notify) {
        PaymentRecord record = recordRepository.findByPayNo(notify.outTradeNo())
                .orElseThrow(() -> new BusinessException("支付单不存在"));
        if (record.getChannel() != notify.channel()) {
            throw new BusinessException("支付渠道不匹配");
        }
        if (record.getStatus() == PayStatus.SUCCESS) {
            return; // 幂等：重复回调不重复记账
        }
        record.markSuccess(notify.tradeNo(), notify.paidAt());
        recordRepository.save(record);

        SaleOrder order = orderRepository.findById(record.getOrderId())
                .orElseThrow(() -> new BusinessException("订单不存在"));
        if (order.canPay()) {
            order.markPaid();
            orderRepository.save(order);
        }
    }

    @Transactional(readOnly = true)
    public PaymentRecord get(String payNo) {
        return recordRepository.findByPayNo(payNo)
                .orElseThrow(() -> new BusinessException("支付单不存在"));
    }

    @Transactional(readOnly = true)
    public List<PaymentRecord> list() {
        return recordRepository.findAllByOrderByCreatedAtDesc();
    }
}
