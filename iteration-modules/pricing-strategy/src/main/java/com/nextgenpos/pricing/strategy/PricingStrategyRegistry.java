package com.nextgenpos.pricing.strategy;

import com.nextgenpos.pricing.exception.BusinessException;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class PricingStrategyRegistry {

    private final Map<String, PricingStrategy> strategies;

    public PricingStrategyRegistry(List<PricingStrategy> strategies) {
        this.strategies = strategies.stream().collect(Collectors.toUnmodifiableMap(
                PricingStrategy::code, Function.identity()));
    }

    public PricingStrategy get(String code) {
        PricingStrategy strategy = strategies.get(code);
        if (strategy == null) {
            throw new BusinessException("定价策略不存在: " + code);
        }
        return strategy;
    }

    public List<PricingStrategy> all() {
        return List.copyOf(strategies.values());
    }
}
