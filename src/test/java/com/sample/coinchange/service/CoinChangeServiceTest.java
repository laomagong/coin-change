package com.sample.coinchange.service;


import com.sample.coinchange.dto.CoinType;
import com.sample.coinchange.exception.CoinChangeException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.concurrent.CountDownLatch;

import static org.junit.jupiter.api.Assertions.*;

class CoinChangeServiceTest {

    private CoinChangeService service;

    @BeforeEach
    void setup() {
        service = new CoinChangeService();
    }

    @Test
    void testValidChange() {
        Map<CoinType, Integer> change = service.getChangeForBill(1);
        assertTrue(change.get(CoinType.QUARTER) == 4);

        change = service.getChangeForBill(2);
        assertTrue(change.get(CoinType.QUARTER) == 8);

        change = service.getChangeForBill(5);
        assertTrue(change.get(CoinType.QUARTER) == 20);

        change = service.getChangeForBill(10);
        assertTrue(change.get(CoinType.QUARTER) == 40);

        change = service.getChangeForBill(20);
        assertTrue(change.get(CoinType.QUARTER) == 28);
        assertTrue(change.get(CoinType.DIME) == 100);
        assertTrue(change.get(CoinType.NICKEL) == 60);
    }

    @Test
    void testInvalidBill() {
        assertThrows(CoinChangeException.class, () -> service.getChangeForBill(3));
        assertThrows(CoinChangeException.class, () -> service.getChangeForBill(22));
    }

    @Test
    void testNotEnoughCoins() {
        assertThrows(CoinChangeException.class, () -> service.getChangeForBill(50));
        assertThrows(CoinChangeException.class, () -> service.getChangeForBill(100));
    }

    @Test
    void testConcurrentRequestsSafety() throws InterruptedException {
        // Total coin inventory is $41, so 30 concurrent change requests should not result any exception
        // and total coins in inventory in the end should be greater than 0

        int threads = 30;
        CountDownLatch latch = new CountDownLatch(threads);

        Runnable task = () -> {
            try {
                service.getChangeForBill(1);
            } catch (Exception ignored) {
            } finally {
                latch.countDown();
            }
        };

        for (int i = 0; i < threads; i++) {
            new Thread(task).start();
        }

        latch.await();

        int totalRemaining = service.getCoinInventory().values().stream()
                .mapToInt(Integer::intValue).sum();

        // should not go below 0
        assertTrue(totalRemaining >= 0);
    }

    @Test
    void testConcurrentRequestsSafety2() throws InterruptedException {
        // Total coin inventory is $41, so 41 concurrent change requests should drain all the coins
        // but without causing any exception

        int threads = 41;
        CountDownLatch latch = new CountDownLatch(threads);

        Runnable task = () -> {
            try {
                service.getChangeForBill(1);
            } catch (Exception ignored) {
            } finally {
                latch.countDown();
            }
        };

        for (int i = 0; i < threads; i++) {
            new Thread(task).start();
        }

        latch.await();

        int totalRemaining = service.getCoinInventory().values().stream()
                .mapToInt(Integer::intValue).sum();

        // should not go below 0
        assertTrue(totalRemaining == 0);
    }
}