package com.zuvomo.signals.controller;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;

import com.zuvomo.signals.price.PriceClient;
import com.zuvomo.signals.repository.TradingSignalRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class SignalControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TradingSignalRepository repository;

    @BeforeEach
    void cleanDatabase() {
        repository.deleteAll();
    }

    @Test
    void createListGetStatusAndDeleteSignal() throws Exception {
        String response = mockMvc.perform(post("/api/signals")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "symbol": "BTCUSDT",
                                  "direction": "BUY",
                                  "entryPrice": 60000,
                                  "stopLoss": 59000,
                                  "targetPrice": 62000,
                                  "entryTime": "2026-06-27T07:00:00Z",
                                  "expiryTime": "2099-06-27T07:00:00Z"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.symbol").value("BTCUSDT"))
                .andExpect(jsonPath("$.status").value("OPEN"))
                .andReturn()
                .getResponse()
                .getContentAsString();

        String id = response.replaceAll(".*\\\"id\\\":(\\d+).*", "$1");

        mockMvc.perform(get("/api/signals"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        mockMvc.perform(get("/api/signals/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(Integer.parseInt(id)));

        mockMvc.perform(get("/api/signals/{id}/status", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("OPEN"));

        mockMvc.perform(delete("/api/signals/{id}", id))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/signals/{id}", id))
                .andExpect(status().isNotFound());
    }

    @Test
    void invalidBuySignalReturnsBadRequest() throws Exception {
        mockMvc.perform(post("/api/signals")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "symbol": "BTCUSDT",
                                  "direction": "BUY",
                                  "entryPrice": 60000,
                                  "stopLoss": 61000,
                                  "targetPrice": 62000,
                                  "entryTime": "2026-06-27T07:00:00Z",
                                  "expiryTime": "2099-06-27T07:00:00Z"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Bad request"));
    }

    @TestConfiguration
    static class FixedPriceClientConfiguration {

        @Bean
        @Primary
        PriceClient fixedPriceClient() {
            return symbol -> new BigDecimal("61000");
        }
    }
}
