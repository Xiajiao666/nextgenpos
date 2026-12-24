package com.nextgenpos.posflow;

import com.nextgenpos.posflow.domain.Product;
import com.nextgenpos.posflow.domain.ReturnOrder;
import com.nextgenpos.posflow.domain.SaleOrder;
import com.nextgenpos.posflow.repo.ProductRepository;
import com.nextgenpos.posflow.repo.ReturnOrderRepository;
import com.nextgenpos.posflow.repo.SaleOrderRepository;
import com.nextgenpos.posflow.service.BizException;
import com.nextgenpos.posflow.service.PosService;
import com.nextgenpos.posflow.web.Dto.CheckoutReq;
import com.nextgenpos.posflow.web.Dto.HoldReq;
import com.nextgenpos.posflow.web.Dto.LineReq;
import com.nextgenpos.posflow.web.Dto.ReturnLineReq;
import com.nextgenpos.posflow.web.Dto.ReturnReq;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 核心业务规则测试：下单事务扣库存、现金不足回滚、挂单结算、
 * 部分退货/超退拦截、仪表盘聚合。
 */
@SpringBootTest
class PosFlowApplicationTests {

    @Autowired PosService posService;
    @Autowired ProductRepository productRepository;
    @Autowired SaleOrderRepository saleOrderRepository;
    @Autowired ReturnOrderRepository returnOrderRepository;

    private Long colaId;
    private Long penId;

    @BeforeEach
    void setUp() {
        returnOrderRepository.deleteAll();
        saleOrderRepository.deleteAll();
        productRepository.deleteAll();
        Product cola = productRepository.save(new Product("P1001", "可口可乐 330ml", "饮料", new BigDecimal("2.50"), 120));
        Product pen = productRepository.save(new Product("P1007", "蓝色圆珠笔", "文具", new BigDecimal("4.50"), 25));
        colaId = cola.getId();
        penId = pen.getId();
    }

    private HoldReq twoCola() {
        return new HoldReq("测试收银员", List.of(new LineReq(colaId, 2)));
    }

    @Test
    void contextLoads() {
        assertTrue(productRepository.count() >= 2);
    }

    @Test
    void checkoutCash_shouldPersistOrderPaymentAndDeductStock() {
        SaleOrder order = posService.checkoutDirect(twoCola(),
                new CheckoutReq("CASH", new BigDecimal("10.00")));

        assertEquals("PAID", order.getStatus());
        assertEquals(new BigDecimal("5.00"), order.getTotalAmount());
        assertEquals(new BigDecimal("5.00"), order.getChangeDue());
        assertEquals(118, productRepository.findById(colaId).orElseThrow().getStock());
        assertEquals(1, saleOrderRepository.count());
    }

    @Test
    void checkout_withInsufficientCash_shouldRejectAndNotCreateOrder() {
        assertThrows(BizException.class, () -> posService.checkoutDirect(twoCola(),
                new CheckoutReq("CASH", new BigDecimal("3.00"))));
        assertEquals(0, saleOrderRepository.count());
        assertEquals(120, productRepository.findById(colaId).orElseThrow().getStock(),
                "现金不足时库存不应被扣减");
    }

    @Test
    void holdThenCheckout_shouldOnlyDeductStockAtPayment() {
        SaleOrder held = posService.createHold(twoCola());
        assertEquals("HELD", held.getStatus());
        assertEquals(120, productRepository.findById(colaId).orElseThrow().getStock(),
                "挂单阶段不扣库存");

        SaleOrder paid = posService.checkoutHold(held.getId(),
                new CheckoutReq("WECHAT", null));
        assertEquals("PAID", paid.getStatus());
        assertEquals("WECHAT", paid.getPayType());
        assertEquals(118, productRepository.findById(colaId).orElseThrow().getStock());
    }

    @Test
    void partialReturn_thenOverReturnMustBeRejected() {
        SaleOrder order = posService.checkoutDirect(
                new HoldReq("测试收银员", List.of(new LineReq(penId, 2))),
                new CheckoutReq("CASH", new BigDecimal("10.00")));
        Long itemId = order.getItems().get(0).getId();
        assertEquals(23, productRepository.findById(penId).orElseThrow().getStock());

        ReturnOrder ret = posService.createReturn(new ReturnReq(
                order.getId(), "顾客要求退货", "值班经理",
                List.of(new ReturnLineReq(itemId, 1))));
        assertEquals(new BigDecimal("4.50"), ret.getTotalRefund());
        assertEquals("PARTIALLY_RETURNED", saleOrderRepository.findById(order.getId()).orElseThrow().getStatus());
        assertEquals(24, productRepository.findById(penId).orElseThrow().getStock(), "退货后库存回库");
        assertEquals(1, returnOrderRepository.count());

        assertThrows(BizException.class, () -> posService.createReturn(new ReturnReq(
                order.getId(), "超量退货", "值班经理",
                List.of(new ReturnLineReq(itemId, 2)))),
                "剩余可退 1 件，退 2 件必须被拦截");
    }

    @Test
    void dashboard_shouldAggregateSalesRefundAndTopProducts() {
        SaleOrder order = posService.checkoutDirect(
                new HoldReq("测试收银员", List.of(
                        new LineReq(colaId, 2), new LineReq(penId, 1))),
                new CheckoutReq("CASH", new BigDecimal("20.00")));
        Long itemId = order.getItems().stream()
                .filter(i -> i.getProductId().equals(penId)).findFirst().orElseThrow().getId();
        posService.createReturn(new ReturnReq(order.getId(), "退货", "经理",
                List.of(new ReturnLineReq(itemId, 1))));

        Map<String, Object> d = posService.dashboard();
        assertEquals(1, d.get("orderCount"));
        assertEquals(new BigDecimal("9.50"), d.get("grossSales"));
        assertEquals(new BigDecimal("4.50"), d.get("refundedAmount"));
        assertEquals(new BigDecimal("5.00"), d.get("netSales"));
        assertEquals(1, d.get("returnCount"));
        assertEquals(7, ((List<?>) d.get("trendLabels")).size());
        assertEquals(2, ((List<?>) d.get("topProducts")).size());
    }
}
