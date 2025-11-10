package com.sample.coinchange.controller;

import com.sample.coinchange.dto.CoinType;
import com.sample.coinchange.service.CoinChangeService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@Slf4j
public class CoinChangeController {
    private final CoinChangeService coinChangeService;

    public CoinChangeController(CoinChangeService coinChangeService) {
        this.coinChangeService = coinChangeService;
    }

    @GetMapping(value = "/api/change/{bill}",
                produces = MediaType.APPLICATION_JSON_VALUE)
    public Map<CoinType, Integer> calculateChange(@PathVariable Integer bill) {
        log.info("Calculating change for {}", bill);

        return coinChangeService.getChangeForBill(bill);
    }

    @GetMapping(value = "/api/change/inventory",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public Map<CoinType, Integer> retrieveCoinInventory() {
        log.info("Retrieve current coin inventory");

        return coinChangeService.getCoinInventory();
    }
}
