package com.sample.coinchange.service;

import com.sample.coinchange.dto.CoinType;
import com.sample.coinchange.exception.CoinChangeException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.locks.ReentrantLock;

import static com.sample.coinchange.dto.CoinType.*;


@Service
@Slf4j
public class CoinChangeService {

    // Accepted bills
    private static final Set<Integer> VALID_BILLS = new TreeSet<>(Arrays.asList(1, 2, 5, 10, 20, 50, 100));

    // Coin denominations
    private static final CoinType[] COIN_TYPES = {QUARTER, DIME, NICKEL, PENNY};


    // Maintain finite coin stock
    private final Map<CoinType, Integer> coinInventoryMap = new EnumMap<>(CoinType.class);
    private final ReentrantLock lock = new ReentrantLock();

    public CoinChangeService() {
        // Initialize with 100 of each coin
        for (CoinType coin : COIN_TYPES) {
            coinInventoryMap.put(coin, 100);
        }
    }

    public Map<CoinType, Integer> getChangeForBill(int bill) {
        log.info("Request to change bill with amount of ${}", bill);
        validateBill(bill);

        Map<CoinType, Integer> resultMap = new EnumMap<>(CoinType.class);

        lock.lock();
        try {

            double remaining = bill;

            for (CoinType coinType : COIN_TYPES) {
                int available = coinInventoryMap.get(coinType);
                int needed = (int) Math.floor(remaining / coinType.getAmount().doubleValue());

                int used = Math.min(needed, available);
                if (used > 0) {
                    resultMap.put(coinType, used);
                    remaining = Math.round((remaining - used * coinType.getAmount().doubleValue()) * 100.0) / 100.0;
                }
            }

            if (remaining > 0.001) {
                log.warn("Not enough coins available to make change for ${}", bill);
                throw new CoinChangeException("Not enough coins available to make change for $" + bill);
            }

            // Update inventory: deduct used coins from inventory
            resultMap.forEach((coin, used) ->
                    coinInventoryMap.put(coin, coinInventoryMap.get(coin) - used));

            log.info("After change in the amount of ${}, current coin inventory: {}", bill, coinInventoryMap);
            System.out.println("After change in the amount of $" + bill + " , current coin inventory: " + coinInventoryMap);
        } finally {
            lock.unlock();
        }

        return resultMap;
    }

    public Map<CoinType, Integer> getCoinInventory() {
        lock.lock();
        try {
            log.info("Current coin inventory: {}", coinInventoryMap);
            return new EnumMap<>(coinInventoryMap);
        } finally {
            lock.unlock();
        }
    }

    private void validateBill(int bill) {
        if (!VALID_BILLS.contains(bill)) {
            log.warn("Invalid change bill request in the amount: ${}. Accepted bills are (1, 2, 5, 10, 20, 50, 100) only", bill);
            throw new CoinChangeException("Invalid bill amount: " + bill + ". Accepted bills are (1, 2, 5, 10, 20, 50, 100) only");
        }
    }

}
