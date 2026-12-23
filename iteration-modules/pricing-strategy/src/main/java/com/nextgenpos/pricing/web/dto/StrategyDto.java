package com.nextgenpos.pricing.web.dto;

import com.nextgenpos.pricing.strategy.PricingStrategy;

public record StrategyDto(String code, String name) {
    public static StrategyDto from(PricingStrategy strategy) {
        return new StrategyDto(strategy.code(), strategy.name());
    }
}
