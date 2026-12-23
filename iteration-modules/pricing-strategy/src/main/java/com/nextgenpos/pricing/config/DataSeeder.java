package com.nextgenpos.pricing.config;

import com.nextgenpos.pricing.domain.SaleOrder;
import com.nextgenpos.pricing.domain.SaleOrderRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class DataSeeder implements CommandLineRunner {

    private final SaleOrderRepository orderRepository;

    public DataSeeder(SaleOrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @Override
    public void run(String... args) {
        orderRepository.findById(10L).orElseGet(() -> orderRepository.save(
                new SaleOrder(10L, "SO20261217001", new BigDecimal("1200.00"), "NextGenPos 商品订单")));
    }
}
