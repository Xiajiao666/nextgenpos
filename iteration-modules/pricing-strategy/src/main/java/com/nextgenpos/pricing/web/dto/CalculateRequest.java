package com.nextgenpos.pricing.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CalculateRequest(
        @NotNull Long orderId,
        @NotBlank String strategyCode) {
}
