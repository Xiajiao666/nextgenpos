package com.nextgenpos.payment.domain;

import com.nextgenpos.payment.model.PayChannel;
import com.nextgenpos.payment.model.PayStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface PaymentRecordRepository extends JpaRepository<PaymentRecord, Long> {

    Optional<PaymentRecord> findByPayNo(String payNo);

    Optional<PaymentRecord> findByOrderIdAndChannelAndStatusIn(
            Long orderId, PayChannel channel, Collection<PayStatus> statuses);

    Optional<PaymentRecord> findByChannelAndTradeNo(PayChannel channel, String tradeNo);

    List<PaymentRecord> findAllByOrderByCreatedAtDesc();
}
