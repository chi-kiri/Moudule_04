package com.example.productservice;

import com.example.productservice.config.RedissonConfig;
import com.example.productservice.dto.PurchaseResult;
import com.example.productservice.service.ProductService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.support.TransactionTemplate;
import java.util.ArrayList;
import java.util.List;
import java.util.HashSet;
import java.util.concurrent.*;
import static org.assertj.core.api.Assertions.*;
import static com.example.productservice.dto.PurchaseResult.Status.*;

@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:flashsale;DB_CLOSE_DELAY=-1",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.datasource.username=sa", "spring.datasource.password="
})
@EnabledIfEnvironmentVariable(named = "RUN_REDIS_TESTS", matches = "true")
class ProductLockTest {
    @Autowired ProductService service;
    @Autowired RedissonClient redisson;
    @Autowired JdbcTemplate jdbc;
    @Autowired TransactionTemplate transaction;
    @Value("${spring.data.redis.host}") String host;
    @Value("${spring.data.redis.port}") int port;

    @Test
    void oneItemForOneHundredCustomers() throws Exception {
        assertConcurrentPurchases(1L, 1);
    }

    @Test
    void tenItemsForOneHundredCustomers() throws Exception {
        assertConcurrentPurchases(2L, 10);
    }

    private void assertConcurrentPurchases(Long id, int stock) throws Exception {
        jdbc.update("DELETE FROM purchase_orders WHERE product_id = ?", id);
        jdbc.update("UPDATE products SET quantity = ? WHERE id = ?", stock, id);
        RedissonClient other = new RedissonConfig().redissonClient(host, port);
        ExecutorService executor = Executors.newFixedThreadPool(100);
        try {
            ProductService second = new ProductService(jdbc, other, transaction);
            CyclicBarrier barrier = new CyclicBarrier(100);
            List<Future<PurchaseResult>> requests = new ArrayList<>();
            for (int i = 0; i < 100; i++) {
                ProductService target = i % 2 == 0 ? service : second;
                requests.add(executor.submit(() -> {
                    barrier.await(10, TimeUnit.SECONDS);
                    return target.purchaseProduct(id);
                }));
            }
            List<PurchaseResult> results = new ArrayList<>();
            for (var request : requests) results.add(request.get(30, TimeUnit.SECONDS));
            assertThat(results.stream().filter(r -> r.status() == SUCCESS).count()).isEqualTo(stock);
            assertThat(results.stream().filter(r -> r.status() == OUT_OF_STOCK).count()).isEqualTo(100 - stock);
            var ids = new HashSet<>(results.stream().filter(r -> r.status() == SUCCESS).map(PurchaseResult::orderId).toList());
            assertThat(ids).hasSize(stock).doesNotContainNull();
            assertThat(service.getProduct(id).quantity()).isZero();
            assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM purchase_orders WHERE product_id = ?", Integer.class, id)).isEqualTo(stock);
            assertThat(redisson.getLock("lock:product:" + id).isLocked()).isFalse();
        } finally {
            executor.shutdownNow();
            other.shutdown();
        }
    }

    @Test
    void missingProductReleasesLock() {
        assertThat(service.purchaseProduct(999L).status()).isEqualTo(NOT_FOUND);
        assertThat(redisson.getLock("lock:product:999").isLocked()).isFalse();
    }
}
