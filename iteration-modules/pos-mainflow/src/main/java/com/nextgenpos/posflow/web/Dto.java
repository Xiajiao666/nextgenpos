package com.nextgenpos.posflow.web;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.List;

/**
 * 接口请求/响应 DTO 集合。响应直接返回领域对象（Jackson 序列化），
 * 请求入参使用带校验的 record。
 */
public final class Dto {

    private Dto() {
    }

    public record LineReq(
            @NotNull(message = "商品 id 不能为空") Long productId,
            @NotNull @Min(value = 1, message = "数量至少为 1") Integer quantity) {
    }

    /** 挂单：只需要收银员和购物车行 */
    public record HoldReq(
            @NotBlank(message = "收银员不能为空") String cashier,
            @NotEmpty(message = "购物车不能为空") List<LineReq> items) {
    }

    /** 结算：支付方式 + 实收现金（非现金时 cashTendered 可等于应付） */
    public record CheckoutReq(
            @NotBlank(message = "支付方式不能为空") String payType,
            BigDecimal cashTendered) {
    }

    public record ReturnLineReq(
            @NotNull(message = "明细 id 不能为空") Long orderItemId,
            @NotNull @Min(value = 1, message = "退货数量至少为 1") Integer quantity) {
    }

    public record ReturnReq(
            @NotNull(message = "销售单 id 不能为空") Long saleId,
            String reason,
            @NotBlank(message = "操作员不能为空") String operator,
            @NotEmpty(message = "退货明细不能为空") List<ReturnLineReq> items) {
    }

    public record ApiError(String code, String message) {
    }
}
