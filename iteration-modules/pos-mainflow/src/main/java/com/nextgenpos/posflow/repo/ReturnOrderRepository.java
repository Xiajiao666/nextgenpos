package com.nextgenpos.posflow.repo;

import com.nextgenpos.posflow.domain.ReturnOrder;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReturnOrderRepository extends JpaRepository<ReturnOrder, Long> {

    List<ReturnOrder> findAllByOrderByCreatedAtDesc();
}
