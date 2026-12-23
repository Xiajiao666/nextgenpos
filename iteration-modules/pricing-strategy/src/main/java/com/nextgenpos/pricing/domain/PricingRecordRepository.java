package com.nextgenpos.pricing.domain;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PricingRecordRepository extends JpaRepository<PricingRecord, Long> {
    List<PricingRecord> findAllByOrderByCreatedAtDesc();
}
