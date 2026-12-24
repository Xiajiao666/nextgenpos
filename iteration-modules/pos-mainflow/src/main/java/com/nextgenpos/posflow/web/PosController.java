package com.nextgenpos.posflow.web;

import com.nextgenpos.posflow.domain.Product;
import com.nextgenpos.posflow.domain.ReturnOrder;
import com.nextgenpos.posflow.domain.SaleOrder;
import com.nextgenpos.posflow.service.PosService;
import com.nextgenpos.posflow.web.Dto.CheckoutReq;
import com.nextgenpos.posflow.web.Dto.HoldReq;
import com.nextgenpos.posflow.web.Dto.LineReq;
import com.nextgenpos.posflow.web.Dto.ReturnReq;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * POS 主流程 REST 接口：商品、挂单、销售、退货、仪表盘。
 */
@RestController
@RequestMapping("/api")
public class PosController {

    private final PosService posService;

    public PosController(PosService posService) {
        this.posService = posService;
    }

    @GetMapping("/products")
    public List<Product> products(@RequestParam(required = false) String keyword) {
        return posService.listProducts(keyword);
    }

    // ---- 挂单 ----

    @PostMapping("/holds")
    @ResponseStatus(HttpStatus.CREATED)
    public SaleOrder hold(@Valid @RequestBody HoldReq req) {
        return posService.createHold(req);
    }

    @GetMapping("/holds")
    public List<SaleOrder> holds() {
        return posService.listHolds();
    }

    @DeleteMapping("/holds/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cancelHold(@PathVariable Long id) {
        posService.cancelHold(id);
    }

    @PostMapping("/holds/{id}/checkout")
    public SaleOrder checkoutHold(@PathVariable Long id, @Valid @RequestBody CheckoutReq req) {
        return posService.checkoutHold(id, req);
    }

    // ---- 销售 ----

    /** 直接开单并结算：购物车与支付信息在一个 JSON 请求体中提交 */
    @PostMapping("/sales")
    @ResponseStatus(HttpStatus.CREATED)
    public SaleOrder checkout(@Valid @RequestBody CheckoutBundle bundle) {
        HoldReq order = new HoldReq(bundle.cashier(), bundle.items());
        CheckoutReq pay = new CheckoutReq(
                bundle.payType() == null ? "CASH" : bundle.payType(),
                bundle.cashTendered());
        return posService.checkoutDirect(order, pay);
    }

    @GetMapping("/orders")
    public List<SaleOrder> orders(@RequestParam(required = false) String keyword) {
        return posService.listOrders(keyword);
    }

    @GetMapping("/orders/{id}")
    public SaleOrder order(@PathVariable Long id) {
        return posService.getOrder(id);
    }

    // ---- 退货 ----

    @PostMapping("/returns")
    @ResponseStatus(HttpStatus.CREATED)
    public ReturnOrder doReturn(@Valid @RequestBody ReturnReq req) {
        return posService.createReturn(req);
    }

    @GetMapping("/returns")
    public List<ReturnOrder> returns() {
        return posService.listReturns();
    }

    // ---- 仪表盘 ----

    @GetMapping("/dashboard")
    public Map<String, Object> dashboard() {
        return posService.dashboard();
    }

    /** 销售结算请求体：收银员 + 购物车行 + 支付方式/实收现金 */
    public record CheckoutBundle(
            @NotBlank(message = "收银员不能为空") String cashier,
            @NotEmpty(message = "购物车不能为空") List<LineReq> items,
            String payType,
            BigDecimal cashTendered) {
    }
}
