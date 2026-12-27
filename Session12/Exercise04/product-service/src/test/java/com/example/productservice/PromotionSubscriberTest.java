package com.example.productservice;

import com.example.productservice.service.ProductService;
import jakarta.persistence.EntityManagerFactory;
import org.hibernate.SessionFactory;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.jdbc.core.JdbcTemplate;
import java.math.BigDecimal;
import java.time.Duration;
import static org.assertj.core.api.Assertions.*;

@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:promotions;DB_CLOSE_DELAY=-1",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.datasource.username=sa", "spring.datasource.password=",
    "spring.cache.redis.key-prefix=session12-ex04-test:",
    "spring.jpa.properties.hibernate.generate_statistics=true"
})
@EnabledIfEnvironmentVariable(named = "RUN_REDIS_TESTS", matches = "true")
class PromotionSubscriberTest {
    @Autowired ProductService service;
    @Autowired StringRedisTemplate redis;
    @Autowired JdbcTemplate jdbc;
    @Autowired EntityManagerFactory emf;

    @Test
    void promotionEventEvictsOnlyUpdatedProduct() throws Exception {
        String key1 = "session12-ex04-test:products::1";
        String key2 = "session12-ex04-test:products::2";
        redis.delete(key1);
        redis.delete(key2);
        var old = service.getProduct(1L);
        service.getProduct(2L);
        assertThat(redis.hasKey(key1)).isTrue();
        var stats = emf.unwrap(SessionFactory.class).getStatistics();
        stats.clear();
        assertThat(service.getProduct(1L)).isEqualTo(old);
        assertThat(stats.getPrepareStatementCount()).isZero();
        BigDecimal newPrice = old.promotionPrice().subtract(new BigDecimal("1000.00"));
        jdbc.update("UPDATE products SET promotion_price = ? WHERE id = 1", newPrice);
        assertThat(redis.convertAndSend("promotion-updates", "1")).isGreaterThanOrEqualTo(1);
        long deadline = System.nanoTime() + Duration.ofSeconds(5).toNanos();
        while (Boolean.TRUE.equals(redis.hasKey(key1)) && System.nanoTime() < deadline) Thread.sleep(10);
        assertThat(redis.hasKey(key1)).isFalse();
        assertThat(redis.hasKey(key2)).isTrue();
        stats.clear();
        assertThat(service.getProduct(1L).promotionPrice()).isEqualByComparingTo(newPrice);
        assertThat(stats.getPrepareStatementCount()).isEqualTo(1);
        assertThat(service.getProduct(1L).promotionPrice()).isEqualByComparingTo(newPrice);
        assertThat(stats.getPrepareStatementCount()).isEqualTo(1);
    }
}
