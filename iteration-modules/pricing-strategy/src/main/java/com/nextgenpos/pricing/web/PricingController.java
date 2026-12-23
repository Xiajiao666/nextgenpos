package com.nextgenpos.pricing.web;

import com.nextgenpos.pricing.domain.SaleOrderRepository;
import com.nextgenpos.pricing.exception.BusinessException;
import com.nextgenpos.pricing.model.PricingResult;
import com.nextgenpos.pricing.service.PricingService;
import com.nextgenpos.pricing.web.dto.CalculateRequest;
import com.nextgenpos.pricing.web.dto.StrategyDto;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
public class PricingController {

    private final PricingService pricingService;
    private final SaleOrderRepository orderRepository;

    public PricingController(PricingService pricingService, SaleOrderRepository orderRepository) {
        this.pricingService = pricingService;
        this.orderRepository = orderRepository;
    }

    @GetMapping("/orders/{id}")
    public Object order(@PathVariable Long id) {
        return orderRepository.findById(id).orElseThrow(() -> new BusinessException("订单不存在"));
    }

    @GetMapping("/strategies")
    public List<StrategyDto> strategies(@RequestParam Long orderId) {
        return pricingService.availableStrategies(orderId).stream().map(StrategyDto::from).toList();
    }

    @PostMapping("/pricing/preview")
    public PricingResult preview(@RequestBody @Valid CalculateRequest request) {
        return pricingService.preview(request.orderId(), request.strategyCode());
    }

    @PostMapping("/pricing/calculate")
    public PricingResult calculate(@RequestBody @Valid CalculateRequest request) {
        return pricingService.calculate(request.orderId(), request.strategyCode());
    }

    @GetMapping("/pricing/records")
    public List<PricingResult> records() {
        return pricingService.records();
    }

    @GetMapping("/pricing/records/{id}")
    public PricingResult record(@PathVariable Long id) {
        return pricingService.record(id);
    }
}
