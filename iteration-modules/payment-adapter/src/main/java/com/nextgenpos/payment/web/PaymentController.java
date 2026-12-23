package com.nextgenpos.payment.web;

import com.nextgenpos.payment.adapter.PaymentTarget;
import com.nextgenpos.payment.adapter.PaymentTargetRegistry;
import com.nextgenpos.payment.domain.SaleOrderRepository;
import com.nextgenpos.payment.exception.BusinessException;
import com.nextgenpos.payment.model.PayChannel;
import com.nextgenpos.payment.model.PayNotify;
import com.nextgenpos.payment.service.PaymentService;
import com.nextgenpos.payment.web.dto.CreatePaymentCommand;
import com.nextgenpos.payment.web.dto.OrderDto;
import com.nextgenpos.payment.web.dto.PayResponse;
import com.nextgenpos.payment.web.dto.PaymentRecordDto;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api")
public class PaymentController {

    private final PaymentService paymentService;
    private final PaymentTargetRegistry registry;
    private final SaleOrderRepository orderRepository;

    public PaymentController(PaymentService paymentService,
                             PaymentTargetRegistry registry,
                             SaleOrderRepository orderRepository) {
        this.paymentService = paymentService;
        this.registry = registry;
        this.orderRepository = orderRepository;
    }

    @GetMapping("/orders/{id}")
    public OrderDto order(@PathVariable Long id) {
        return orderRepository.findById(id)
                .map(OrderDto::from)
                .orElseThrow(() -> new BusinessException("订单不存在"));
    }

    @PostMapping("/payments")
    public PayResponse create(@RequestBody @Valid CreatePaymentCommand command) {
        return paymentService.createPayment(command.orderId(), command.channel());
    }

    @GetMapping("/payments/{payNo}")
    public PaymentRecordDto detail(@PathVariable String payNo) {
        return PaymentRecordDto.from(paymentService.get(payNo));
    }

    @GetMapping("/payments")
    public List<PaymentRecordDto> list() {
        return paymentService.list().stream().map(PaymentRecordDto::from).toList();
    }

    /**
     * 渠道异步通知（演示）：先验签，再以 pay_no 幂等推进状态。
     */
    @PostMapping("/payments/notify/{channel}")
    public String notify(@PathVariable PayChannel channel,
                         @RequestParam("out_trade_no") String outTradeNo,
                         @RequestParam("trade_no") String tradeNo,
                         @RequestParam(value = "sign", required = false) String sign) {
        PaymentTarget target = registry.get(channel);
        PayNotify notify = new PayNotify(channel, outTradeNo, tradeNo, sign, LocalDateTime.now());
        if (!target.verifyNotify(notify)) {
            return "FAIL";
        }
        paymentService.confirmPaid(notify);
        return "SUCCESS";
    }
}
