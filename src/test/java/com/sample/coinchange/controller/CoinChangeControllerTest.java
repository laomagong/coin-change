package com.sample.coinchange.controller;


import com.sample.coinchange.dto.CoinType;
import com.sample.coinchange.service.CoinChangeService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class CoinChangeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CoinChangeService changeService;

    @BeforeEach
    void resetInventory() {
        // reset coin inventory to 100 of each before each test
        for (CoinType coin : CoinType.values()) {
            changeService.getCoinInventory().put(coin, 100);
        }
    }

    @Test
    void testValidChangeRequest() throws Exception {
        mockMvc.perform(get("/api/change/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$['0.25']", greaterThanOrEqualTo(1)))
                .andExpect(content().contentType(MediaType.APPLICATION_JSON));
    }

    @Test
    void testInvalidBillRequest() throws Exception {
        mockMvc.perform(get("/api/change/3"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error", is("Invalid bill amount: 3. Accepted bills are (1, 2, 5, 10, 20, 50, 100) only")));
    }

    @Test
    void testInventoryEndpoint() throws Exception {
        mockMvc.perform(get("/api/change/inventory"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$['0.01']", is(100)))
                .andExpect(jsonPath("['0.05']", is(100)))
                .andExpect(jsonPath("['0.10']", is(100)))
                .andExpect(jsonPath("['0.25']", is(100)));
    }

    @Test
    void testNotEnoughCoinsScenario() throws Exception {
        mockMvc.perform(get("/api/change/100"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error", containsString("Not enough coins available")));
    }
}
