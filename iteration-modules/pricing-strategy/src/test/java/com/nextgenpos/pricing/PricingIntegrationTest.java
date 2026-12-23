package com.nextgenpos.pricing;

import com.nextgenpos.pricing.domain.PricingRecordRepository;
import com.nextgenpos.pricing.model.PricingResult;
import com.nextgenpos.pricing.service.PricingService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
class PricingIntegrationTest {

    @Autowired private PricingService pricingService;
    @Autowired private PricingRecordRepository recordRepository;

    @Test
    void calculate_bestPrice_shouldPersistCompleteRecord() {
        PricingResult result = pricingService.calculate(10L, "BEST_PRICE");

        assertThat(result.originalAmount()).isEqualByComparingTo("1200.00");
        assertThat(result.finalAmount()).isEqualByComparingTo("1000.00");
        assertThat(recordRepository.findById(result.id())).isPresent();
    }

    @Test
    void calculate_sequential_shouldPersistPaidAmount() {
        PricingResult result = pricingService.calculate(10L, "DISCOUNT_THEN_REDUCTION");

        assertThat(result.discountAmount()).isEqualByComparingTo("320.00");
        assertThat(result.paidAmount()).isEqualByComparingTo("880.00");
    }

    @Test
    void records_shouldContainCalculatedOrder() {
        PricingResult result = pricingService.calculate(10L, "FIXED_DISCOUNT");

        assertThat(pricingService.records()).anyMatch(r -> r.id().equals(result.id()));
    }
}
