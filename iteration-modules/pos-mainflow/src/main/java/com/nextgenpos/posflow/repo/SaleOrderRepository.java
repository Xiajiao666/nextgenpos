package com.nextgenpos.posflow.repo;

import com.nextgenpos.posflow.domain.SaleOrder;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SaleOrderRepository extends JpaRepository<SaleOrder, Long> {

    List<SaleOrder> findByStatusOrderByCreatedAtDesc(String status);

    List<SaleOrder> findAllByOrderByCreatedAtDesc();

    List<SaleOrder> findByOrderNoContainingOrCashierContainingOrderByCreatedAtDesc(
            String orderNo, String cashier);
}
