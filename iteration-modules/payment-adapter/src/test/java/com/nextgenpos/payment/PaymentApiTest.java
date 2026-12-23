package com.nextgenpos.payment;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class PaymentApiTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void cashPay_shouldReturnSuccess() throws Exception {
        mockMvc.perform(post("/api/payments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"orderId\":10,\"channel\":\"CASH\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("SUCCESS"));
    }

    @Test
    void alipayCreate_shouldReturnCashierAction() throws Exception {
        mockMvc.perform(post("/api/payments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"orderId\":10,\"channel\":\"ALIPAY\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.action").value(containsString("/alipay-sim.html")));
    }

    @Test
    void alipayNotify_withInvalidSign_shouldReturnFail() throws Exception {
        mockMvc.perform(post("/api/payments/notify/ALIPAY")
                        .param("out_trade_no", "PAY-NOT-EXIST")
                        .param("trade_no", "T1")
                        .param("sign", "bad-sign"))
                .andExpect(status().isOk())
                .andExpect(content().string("FAIL"));
    }

    @Test
    void unsupportedChannel_shouldReturn400() throws Exception {
        mockMvc.perform(post("/api/payments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"orderId\":10,\"channel\":\"DIGITAL_RMB\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").exists());
    }
}
