package com.nextgenpos.payment.web.dto;

import jakarta.validation.constraints.NotNull;

public record CreatePaymentCommand(
        @NotNull Long orderId,
        @NotNull com.nextgenpos.payment.model.PayChannel channel) {
}
