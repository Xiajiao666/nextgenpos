package com.nextgenpos.payment.config;

import com.nextgenpos.payment.domain.OrderStatus;
import com.nextgenpos.payment.domain.SaleOrder;
import com.nextgenpos.payment.domain.SaleOrderRepository;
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
        orderRepository.findById(10L).orElseGet(() ->
                orderRepository.save(new SaleOrder(
                        10L, "SO20261207001", new BigDecimal("128.00"),
                        "NextGenPos 商品订单", OrderStatus.CREATED)));
    }
}
