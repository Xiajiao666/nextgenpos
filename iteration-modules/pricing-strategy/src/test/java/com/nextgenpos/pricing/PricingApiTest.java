package com.nextgenpos.pricing;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class PricingApiTest {

    @Autowired private MockMvc mockMvc;

    @Test
    void strategies_shouldReturnFourAvailableOptions() throws Exception {
        mockMvc.perform(get("/api/strategies").param("orderId", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(4)));
    }

    @Test
    void preview_bestPrice_shouldReturn1000() throws Exception {
        mockMvc.perform(post("/api/pricing/preview")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"orderId\":10,\"strategyCode\":\"BEST_PRICE\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.finalAmount").value(1000.00));
    }

    @Test
    void calculate_sequential_shouldReturnPaid880() throws Exception {
        mockMvc.perform(post("/api/pricing/calculate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"orderId\":10,\"strategyCode\":\"DISCOUNT_THEN_REDUCTION\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.originalAmount").value(1200.00))
                .andExpect(jsonPath("$.paidAmount").value(880.00));
    }

    @Test
    void preview_unknownStrategy_shouldReturn400() throws Exception {
        mockMvc.perform(post("/api/pricing/preview")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"orderId\":10,\"strategyCode\":\"UNKNOWN\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").exists());
    }
}
