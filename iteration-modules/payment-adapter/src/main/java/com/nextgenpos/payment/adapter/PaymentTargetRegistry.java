package com.nextgenpos.payment.adapter;

import com.nextgenpos.payment.exception.BusinessException;
import com.nextgenpos.payment.model.PayChannel;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 注册表：系统中唯一的支付方式分派点。
 * Spring 自动注入所有 PaymentTarget 实现，新增渠道无需修改这里。
 */
@Component
public class PaymentTargetRegistry {

    private final Map<PayChannel, PaymentTarget> targets;

    public PaymentTargetRegistry(List<PaymentTarget> list) {
        this.targets = list.stream().collect(
                Collectors.toUnmodifiableMap(PaymentTarget::channel, Function.identity()));
    }

    public PaymentTarget get(PayChannel channel) {
        PaymentTarget target = targets.get(channel);
        if (target == null) {
            throw new BusinessException("不支持的支付方式: " + channel);
        }
        return target;
    }

    public int size() {
        return targets.size();
    }
}
