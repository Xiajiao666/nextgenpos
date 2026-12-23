package com.nextgenpos.pricing.strategy;

import com.nextgenpos.pricing.model.PricingContext;

import java.util.List;

public abstract class CompositePricingStrategy implements PricingStrategy {

    protected final List<PricingStrategy> children;

    protected CompositePricingStrategy(List<PricingStrategy> children) {
        this.children = List.copyOf(children);
    }

    @Override
    public boolean supports(PricingContext context) {
        return children.stream().anyMatch(child -> child.supports(context));
    }

    protected List<PricingStrategy> availableChildren(PricingContext context) {
        return children.stream().filter(child -> child.supports(context)).toList();
    }

    public List<PricingStrategy> children() {
        return children;
    }
}
