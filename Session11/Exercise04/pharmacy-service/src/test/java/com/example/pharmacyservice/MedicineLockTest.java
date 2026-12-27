package com.example.pharmacyservice;

import com.example.pharmacyservice.dto.SaleResult;
import com.example.pharmacyservice.service.MedicineService;
import com.example.pharmacyservice.config.RedissonConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import java.util.concurrent.*;
import static org.assertj.core.api.Assertions.*;
import static com.example.pharmacyservice.dto.SaleResult.Status.*;

@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:locktest;DB_CLOSE_DELAY=-1",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.datasource.username=sa", "spring.datasource.password="
})
@EnabledIfEnvironmentVariable(named = "RUN_REDIS_TESTS", matches = "true")
class MedicineLockTest {
    @Autowired MedicineService service;
    @Autowired RedissonClient redisson;
    @Autowired JdbcTemplate jdbc;
    @Value("${spring.data.redis.host}") String host;
    @Value("${spring.data.redis.port}") int port;

    @BeforeEach
    void reset() {
        jdbc.update("UPDATE medicines SET quantity = 1 WHERE id = 1");
    }

    @Test
    void onlyOneOfTwoRedisClientsCanBuyLastMedicine() throws Exception {
        RedissonClient otherClient = new RedissonConfig().redissonClient(host, port);
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            MedicineService otherService = new MedicineService(jdbc, otherClient);
            CyclicBarrier barrier = new CyclicBarrier(2);
            Future<SaleResult> first = executor.submit(() -> { barrier.await(); return service.sellMedicine(1L); });
            Future<SaleResult> second = executor.submit(() -> { barrier.await(); return otherService.sellMedicine(1L); });
            assertThat(java.util.List.of(first.get(10, TimeUnit.SECONDS).status(), second.get(10, TimeUnit.SECONDS).status()))
                    .containsExactlyInAnyOrder(SUCCESS, OUT_OF_STOCK);
            assertThat(service.getMedicine(1L).quantity()).isZero();
            assertThat(redisson.getLock("lock:medicine:1").isLocked()).isFalse();
        } finally {
            executor.shutdownNow();
            otherClient.shutdown();
        }
    }

    @Test
    void busyLockWaitsThreeSecondsWithoutChangingStock() throws Exception {
        var lock = redisson.getLock("lock:medicine:1");
        assertThat(lock.tryLock(0, 5, TimeUnit.SECONDS)).isTrue();
        ExecutorService executor = Executors.newSingleThreadExecutor();
        try {
            long start = System.nanoTime();
            var result = executor.submit(() -> service.sellMedicine(1L)).get(5, TimeUnit.SECONDS);
            long elapsedMs = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start);
            assertThat(result.status()).isEqualTo(BUSY);
            assertThat(elapsedMs).isBetween(2700L, 4500L);
            assertThat(service.getMedicine(1L).quantity()).isEqualTo(1);
            assertThat(lock.isHeldByCurrentThread()).isTrue();
        } finally {
            executor.shutdownNow();
            if (lock.isHeldByCurrentThread()) lock.unlock();
        }
    }

    @Test
    void missingMedicineReleasesLock() {
        assertThat(service.sellMedicine(999L).status()).isEqualTo(NOT_FOUND);
        assertThat(redisson.getLock("lock:medicine:999").isLocked()).isFalse();
    }
}
