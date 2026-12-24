package com.nextgenpos.posflow.service;

import com.nextgenpos.posflow.domain.OrderItem;
import com.nextgenpos.posflow.domain.Product;
import com.nextgenpos.posflow.domain.RefundRecord;
import com.nextgenpos.posflow.domain.ReturnItem;
import com.nextgenpos.posflow.domain.ReturnOrder;
import com.nextgenpos.posflow.domain.SaleOrder;
import com.nextgenpos.posflow.repo.ProductRepository;
import com.nextgenpos.posflow.repo.ReturnOrderRepository;
import com.nextgenpos.posflow.repo.SaleOrderRepository;
import com.nextgenpos.posflow.web.Dto.CheckoutReq;
import com.nextgenpos.posflow.web.Dto.HoldReq;
import com.nextgenpos.posflow.web.Dto.LineReq;
import com.nextgenpos.posflow.web.Dto.ReturnLineReq;
import com.nextgenpos.posflow.web.Dto.ReturnReq;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

/**
 * POS 主流程业务服务。
 *
 * <p>一笔销售 = 一个事务：写销售单、写明细（价格/名称/分类快照）、写支付记录、
 * 条件式原子扣库存，任一步失败整体回滚（对应 s04 笔记 05 节）。
 * 退货同样在一个事务内完成：校验可退数量、累计已退、回库、写退货单与退款记录。
 */
@Service
public class PosService {

    private static final DateTimeFormatter NO_FMT = DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS");
    private static final List<String> PAID_STATUSES = List.of("PAID", "PARTIALLY_RETURNED", "RETURNED");

    private final ProductRepository productRepository;
    private final SaleOrderRepository saleOrderRepository;
    private final ReturnOrderRepository returnOrderRepository;

    public PosService(ProductRepository productRepository,
                      SaleOrderRepository saleOrderRepository,
                      ReturnOrderRepository returnOrderRepository) {
        this.productRepository = productRepository;
        this.saleOrderRepository = saleOrderRepository;
        this.returnOrderRepository = returnOrderRepository;
    }

    // ---------------- 商品 ----------------

    public List<Product> listProducts(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return productRepository.findAll();
        }
        String kw = keyword.trim();
        return productRepository
                .findBySkuContainingIgnoreCaseOrNameContainingIgnoreCaseOrderByIdAsc(kw, kw);
    }

    // ---------------- 挂单 ----------------

    @Transactional
    public SaleOrder createHold(HoldReq req) {
        SaleOrder order = new SaleOrder();
        order.setOrderNo(generateNo("SO"));
        order.setCashier(req.cashier().trim());
        order.setStatus("HELD");
        BigDecimal total = assembleItems(order, req.items());
        order.setTotalAmount(total);
        return saleOrderRepository.save(order);
    }

    public List<SaleOrder> listHolds() {
        return saleOrderRepository.findByStatusOrderByCreatedAtDesc("HELD");
    }

    @Transactional
    public void cancelHold(Long id) {
        SaleOrder order = getOrderOr404(id);
        if (!"HELD".equals(order.getStatus())) {
            throw new BizException("NOT_HELD", "只有挂单状态的销售单可以取消");
        }
        saleOrderRepository.delete(order);
    }

    // ---------------- 销售结算 ----------------

    /** 直接开单并结算（购物车 -> 支付） */
    @Transactional
    public SaleOrder checkoutDirect(HoldReq req, CheckoutReq pay) {
        SaleOrder order = new SaleOrder();
        order.setOrderNo(generateNo("SO"));
        order.setCashier(req.cashier().trim());
        order.setStatus("PENDING");
        BigDecimal total = assembleItems(order, req.items());
        order.setTotalAmount(total);
        saleOrderRepository.save(order);
        return completePayment(order, pay);
    }

    /** 挂单取单后结算 */
    @Transactional
    public SaleOrder checkoutHold(Long holdId, CheckoutReq pay) {
        SaleOrder order = getOrderOr404(holdId);
        if (!"HELD".equals(order.getStatus())) {
            throw new BizException("NOT_HELD", "该销售单不是挂单状态，不能按挂单结算");
        }
        return completePayment(order, pay);
    }

    private SaleOrder completePayment(SaleOrder order, CheckoutReq pay) {
        String payType = pay.payType() == null ? "CASH" : pay.payType().trim().toUpperCase();
        if (!List.of("CASH", "WECHAT", "ALIPAY").contains(payType)) {
            throw new BizException("UNSUPPORTED_PAY_TYPE", "仅支持 CASH / WECHAT / ALIPAY");
        }
        BigDecimal total = order.getTotalAmount();
        BigDecimal tendered = pay.cashTendered();
        if (tendered == null) {
            tendered = total; // 扫码支付默认实收等于应付
        }
        if (tendered.compareTo(total) < 0) {
            throw new BizException("NOT_ENOUGH_CASH",
                    "实收金额 " + tendered + " 元小于应收 " + total + " 元");
        }
        BigDecimal change = payType.equals("CASH")
                ? tendered.subtract(total).setScale(2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

        // 条件式原子扣库存，任一商品库存不足则抛错回滚
        for (OrderItem item : order.getItems()) {
            int rows = productRepository.deductStock(item.getProductId(), item.getQuantity());
            if (rows == 0) {
                Product p = productRepository.findById(item.getProductId()).orElse(null);
                String name = p == null ? String.valueOf(item.getProductId()) : p.getName();
                throw new BizException("NOT_ENOUGH_STOCK", "商品「" + name + "」库存不足，整单已回滚");
            }
        }

        order.setStatus("PAID");
        order.setPayType(payType);
        order.setPayAmount(total);
        order.setCashTendered(tendered);
        order.setChangeDue(change);
        order.setPaidAt(LocalDateTime.now());
        return saleOrderRepository.save(order);
    }

    // ---------------- 订单查询 ----------------

    public List<SaleOrder> listOrders(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return saleOrderRepository.findAllByOrderByCreatedAtDesc();
        }
        String kw = keyword.trim();
        return saleOrderRepository
                .findByOrderNoContainingOrCashierContainingOrderByCreatedAtDesc(kw, kw);
    }

    public SaleOrder getOrder(Long id) {
        return getOrderOr404(id);
    }

    private SaleOrder getOrderOr404(Long id) {
        return saleOrderRepository.findById(id)
                .orElseThrow(() -> new BizException("ORDER_NOT_FOUND", "销售单不存在: " + id));
    }

    // ---------------- 退货 ----------------

    @Transactional
    public ReturnOrder createReturn(ReturnReq req) {
        SaleOrder order = getOrderOr404(req.saleId());
        if (!PAID_STATUSES.contains(order.getStatus())) {
            throw new BizException("ORDER_NOT_PAID", "只有已支付的销售单可以退货，当前状态: " + order.getStatus());
        }

        ReturnOrder ret = new ReturnOrder();
        ret.setReturnNo(generateNo("RT"));
        ret.setSaleId(order.getId());
        ret.setSaleOrderNo(order.getOrderNo());
        ret.setReason(req.reason() == null ? "" : req.reason().trim());
        ret.setOperator(req.operator().trim());

        BigDecimal totalRefund = BigDecimal.ZERO;
        for (ReturnLineReq line : req.items()) {
            OrderItem item = order.getItems().stream()
                    .filter(it -> it.getId().equals(line.orderItemId()))
                    .findFirst()
                    .orElseThrow(() -> new BizException("ITEM_NOT_FOUND",
                            "销售明细不属于该订单: " + line.orderItemId()));
            int returnable = item.getQuantity() - item.getReturnedQuantity();
            if (line.quantity() > returnable) {
                throw new BizException("RETURN_QTY_EXCEEDED",
                        "商品「" + item.getProductName() + "」本次退货 " + line.quantity()
                                + " 件，超过可退数量 " + returnable + " 件");
            }
            BigDecimal subtotal = item.getUnitPrice()
                    .multiply(BigDecimal.valueOf(line.quantity()))
                    .setScale(2, RoundingMode.HALF_UP);
            ret.addItem(new ReturnItem(item.getId(), item.getProductId(), item.getProductName(),
                    item.getUnitPrice(), line.quantity(), subtotal));
            totalRefund = totalRefund.add(subtotal);

            item.setReturnedQuantity(item.getReturnedQuantity() + line.quantity());
            productRepository.addStock(item.getProductId(), line.quantity());
        }
        ret.setTotalRefund(totalRefund);

        // 退款渠道按原支付方式记录：现金单退现金，扫码单按原路退回（演示环境为模拟记录）
        String refundType = "CASH".equals(order.getPayType()) ? "CASH" : "ORIGINAL";
        ret.setRefund(new RefundRecord(ret, refundType, totalRefund));

        boolean allReturned = order.getItems().stream()
                .allMatch(it -> it.getReturnedQuantity().equals(it.getQuantity()));
        order.setStatus(allReturned ? "RETURNED" : "PARTIALLY_RETURNED");

        return returnOrderRepository.save(ret);
    }

    public List<ReturnOrder> listReturns() {
        return returnOrderRepository.findAllByOrderByCreatedAtDesc();
    }

    // ---------------- 经营仪表盘（s06） ----------------

    public Map<String, Object> dashboard() {
        List<SaleOrder> paidOrders = saleOrderRepository.findAll().stream()
                .filter(o -> PAID_STATUSES.contains(o.getStatus()))
                .toList();
        List<ReturnOrder> returns = returnOrderRepository.findAll();

        BigDecimal gross = paidOrders.stream()
                .map(SaleOrder::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal refunded = returns.stream()
                .map(ReturnOrder::getTotalRefund)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        int orderCount = paidOrders.size();
        BigDecimal avg = orderCount == 0 ? BigDecimal.ZERO
                : gross.divide(BigDecimal.valueOf(orderCount), 2, RoundingMode.HALF_UP);

        LocalDate today = LocalDate.now();
        BigDecimal todaySales = paidOrders.stream()
                .filter(o -> o.getPaidAt() != null && o.getPaidAt().toLocalDate().equals(today))
                .map(SaleOrder::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        long todayCount = paidOrders.stream()
                .filter(o -> o.getPaidAt() != null && o.getPaidAt().toLocalDate().equals(today))
                .count();

        // 近 7 日销售趋势（按支付时间）
        DateTimeFormatter dayFmt = DateTimeFormatter.ofPattern("MM-dd");
        Map<String, BigDecimal> trendAmount = new LinkedHashMap<>();
        Map<String, Long> trendCount = new LinkedHashMap<>();
        for (int i = 6; i >= 0; i--) {
            LocalDate d = today.minusDays(i);
            trendAmount.put(d.format(dayFmt), BigDecimal.ZERO);
            trendCount.put(d.format(dayFmt), 0L);
        }
        for (SaleOrder o : paidOrders) {
            if (o.getPaidAt() == null) {
                continue;
            }
            String key = o.getPaidAt().toLocalDate().format(dayFmt);
            if (trendAmount.containsKey(key)) {
                trendAmount.merge(key, o.getTotalAmount(), BigDecimal::add);
                trendCount.merge(key, 1L, Long::sum);
            }
        }

        // 分类销售占比与热销商品（按明细快照聚合，含退货前成交额口径）
        Map<String, BigDecimal> categoryAmount = new LinkedHashMap<>();
        Map<String, int[]> productQty = new LinkedHashMap<>();
        Map<String, BigDecimal> productAmount = new LinkedHashMap<>();
        for (SaleOrder o : paidOrders) {
            for (OrderItem it : o.getItems()) {
                String cat = it.getCategory() == null ? "未分类" : it.getCategory();
                categoryAmount.merge(cat, it.getSubtotal(), BigDecimal::add);
                productQty.computeIfAbsent(it.getProductName(), k -> new int[1])[0] += it.getQuantity();
                productAmount.merge(it.getProductName(), it.getSubtotal(), BigDecimal::add);
            }
        }
        List<Map<String, Object>> topProducts = productQty.entrySet().stream()
                .sorted(Comparator.<Map.Entry<String, int[]>>comparingInt(e -> -e.getValue()[0]))
                .limit(5)
                .map(e -> {
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("name", e.getKey());
                    m.put("quantity", e.getValue()[0]);
                    m.put("amount", productAmount.getOrDefault(e.getKey(), BigDecimal.ZERO));
                    return m;
                })
                .toList();

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("grossSales", gross);
        result.put("refundedAmount", refunded);
        result.put("netSales", gross.subtract(refunded));
        result.put("orderCount", orderCount);
        result.put("avgOrderAmount", avg);
        result.put("todaySales", todaySales);
        result.put("todayOrderCount", todayCount);
        result.put("returnCount", returns.size());
        result.put("trendLabels", new ArrayList<>(trendAmount.keySet()));
        result.put("trendAmount", new ArrayList<>(trendAmount.values()));
        result.put("trendCount", new ArrayList<>(trendCount.values()));
        result.put("categoryAmount", categoryAmount);
        result.put("topProducts", topProducts);
        return result;
    }

    // ---------------- 内部工具 ----------------

    /** 按请求行装配明细，同时做商品存在性与库存前置校验，返回服务端重算总额 */
    private BigDecimal assembleItems(SaleOrder order, List<LineReq> lines) {
        BigDecimal total = BigDecimal.ZERO;
        for (LineReq line : lines) {
            Product p = productRepository.findById(line.productId())
                    .orElseThrow(() -> new BizException("PRODUCT_NOT_FOUND",
                            "商品不存在: id=" + line.productId()));
            if (line.quantity() > p.getStock()) {
                throw new BizException("NOT_ENOUGH_STOCK",
                        "商品「" + p.getName() + "」当前库存 " + p.getStock()
                                + "，不足 " + line.quantity());
            }
            BigDecimal subtotal = p.getPrice()
                    .multiply(BigDecimal.valueOf(line.quantity()))
                    .setScale(2, RoundingMode.HALF_UP);
            OrderItem item = new OrderItem();
            item.setProductId(p.getId());
            item.setProductSku(p.getSku());
            item.setProductName(p.getName());
            item.setCategory(p.getCategory());
            item.setUnitPrice(p.getPrice());
            item.setQuantity(line.quantity());
            item.setSubtotal(subtotal);
            order.addItem(item);
            total = total.add(subtotal);
        }
        return total.setScale(2, RoundingMode.HALF_UP);
    }

    private String generateNo(String prefix) {
        return prefix + LocalDateTime.now().format(NO_FMT)
                + "-" + ThreadLocalRandom.current().nextInt(100, 1000);
    }
}
