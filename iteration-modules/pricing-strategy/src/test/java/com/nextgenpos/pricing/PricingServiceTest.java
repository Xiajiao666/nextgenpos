package com.nextgenpos.pricing;

import com.nextgenpos.pricing.domain.PricingRecord;
import com.nextgenpos.pricing.domain.PricingRecordRepository;
import com.nextgenpos.pricing.domain.SaleOrder;
import com.nextgenpos.pricing.domain.SaleOrderRepository;
import com.nextgenpos.pricing.exception.BusinessException;
import com.nextgenpos.pricing.model.PricingResult;
import com.nextgenpos.pricing.service.PricingService;
import com.nextgenpos.pricing.strategy.FixedDiscountStrategy;
import com.nextgenpos.pricing.strategy.PricingStrategy;
import com.nextgenpos.pricing.strategy.PricingStrategyRegistry;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PricingServiceTest {

    @Mock private SaleOrderRepository orderRepository;
    @Mock private PricingRecordRepository recordRepository;
    @Mock private PricingStrategyRegistry registry;
    @Mock private PricingStrategy unavailable;
    @InjectMocks private PricingService service;

    @Test
    void preview_fixedDiscount_shouldReturnPriceDetails() {
        orderExists();
        when(registry.get("FIXED_DISCOUNT")).thenReturn(new FixedDiscountStrategy());

        PricingResult result = service.preview(10L, "FIXED_DISCOUNT");

        assertThat(result.originalAmount()).isEqualByComparingTo("1200.00");
        assertThat(result.discountAmount()).isEqualByComparingTo("120.00");
        assertThat(result.finalAmount()).isEqualByComparingTo("1080.00");
    }

    @Test
    void calculate_shouldPersistPricingRecord() {
        orderExists();
        when(registry.get("FIXED_DISCOUNT")).thenReturn(new FixedDiscountStrategy());
        when(recordRepository.save(any(PricingRecord.class))).thenAnswer(i -> i.getArgument(0));

        PricingResult result = service.calculate(10L, "FIXED_DISCOUNT");

        verify(recordRepository).save(any(PricingRecord.class));
        assertThat(result.paidAmount()).isEqualByComparingTo("1080.00");
    }

    @Test
    void preview_unavailableStrategy_shouldThrowWithoutSaving() {
        orderExists();
        when(registry.get("EXPIRED")).thenReturn(unavailable);
        when(unavailable.supports(any())).thenReturn(false);

        assertThatThrownBy(() -> service.preview(10L, "EXPIRED"))
                .isInstanceOf(BusinessException.class);
        verifyNoInteractions(recordRepository);
    }

    private void orderExists() {
        when(orderRepository.findById(10L)).thenReturn(Optional.of(
                new SaleOrder(10L, "SO1", new BigDecimal("1200.00"), "商品订单")));
    }
}
