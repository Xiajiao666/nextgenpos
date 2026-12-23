package com.nextgenpos.pricing.service;

import com.nextgenpos.pricing.domain.PricingRecord;
import com.nextgenpos.pricing.domain.PricingRecordRepository;
import com.nextgenpos.pricing.domain.SaleOrder;
import com.nextgenpos.pricing.domain.SaleOrderRepository;
import com.nextgenpos.pricing.exception.BusinessException;
import com.nextgenpos.pricing.model.PricingContext;
import com.nextgenpos.pricing.model.PricingResult;
import com.nextgenpos.pricing.strategy.PricingStrategy;
import com.nextgenpos.pricing.strategy.PricingStrategyRegistry;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class PricingService {

    private final SaleOrderRepository orderRepository;
    private final PricingRecordRepository recordRepository;
    private final PricingStrategyRegistry registry;

    public PricingService(SaleOrderRepository orderRepository,
                          PricingRecordRepository recordRepository,
                          PricingStrategyRegistry registry) {
        this.orderRepository = orderRepository;
        this.recordRepository = recordRepository;
        this.registry = registry;
    }

    public List<PricingStrategy> availableStrategies(Long orderId) {
        PricingContext context = context(orderId);
        return registry.all().stream().filter(strategy -> strategy.supports(context)).toList();
    }

    public PricingResult preview(Long orderId, String strategyCode) {
        PricingContext context = context(orderId);
        SaleOrder order = order(orderId);
        PricingStrategy strategy = registry.get(strategyCode);
        if (!strategy.supports(context)) {
            throw new BusinessException("当前订单不满足该优惠条件或活动已过期");
        }
        return PricingResult.preview(order, strategy.code(), strategy.name(),
                strategy.apply(context.originalAmount(), context));
    }

    @Transactional
    public PricingResult calculate(Long orderId, String strategyCode) {
        PricingResult preview = preview(orderId, strategyCode);
        PricingRecord saved = recordRepository.save(PricingRecord.from(preview));
        return PricingResult.from(saved);
    }

    public List<PricingResult> records() {
        return recordRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(PricingResult::from).toList();
    }

    public PricingResult record(Long id) {
        return recordRepository.findById(id).map(PricingResult::from)
                .orElseThrow(() -> new BusinessException("定价记录不存在"));
    }

    private PricingContext context(Long orderId) {
        SaleOrder order = order(orderId);
        return new PricingContext(order.getOrderNo(), order.getAmount(), LocalDate.now());
    }

    private SaleOrder order(Long orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new BusinessException("订单不存在"));
    }
}
