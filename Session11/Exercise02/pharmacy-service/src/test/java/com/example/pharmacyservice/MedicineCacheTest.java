package com.example.pharmacyservice;

import com.example.pharmacyservice.dto.MedicineResponse;
import com.example.pharmacyservice.dto.MedicineUpdateRequest;
import java.math.BigDecimal;
import jakarta.persistence.EntityManagerFactory;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import com.example.pharmacyservice.service.MedicineService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cache.CacheManager;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.server.ResponseStatusException;

import static org.assertj.core.api.Assertions.*;

// Chạy với Redis thật; H2 chỉ thay PostgreSQL trong bài test.
@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:pharmacy;DB_CLOSE_DELAY=-1",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.datasource.username=sa", "spring.datasource.password=",
    "spring.cache.redis.key-prefix=session11-ex02-test:",
    "spring.jpa.properties.hibernate.generate_statistics=true"
})
@EnabledIfEnvironmentVariable(named = "RUN_REDIS_TESTS", matches = "true")
class MedicineCacheTest {
    @Autowired MedicineService service;
    @Autowired CacheManager cacheManager;
    @Autowired StringRedisTemplate redis;
    @Autowired EntityManagerFactory entityManagerFactory;
    private Statistics statistics() {
        return entityManagerFactory.unwrap(SessionFactory.class).getStatistics();
    }

    @BeforeEach
    void resetCache() {
        redis.delete("session11-ex02-test:medicines::1");
        redis.delete("session11-ex02-test:medicines::2");
        redis.delete("session11-ex02-test:medicines::999");
        statistics().clear();
    }

    @Test
    void secondReadUsesRedisAndEvictionQueriesDatabaseAgain() {
        assertThat(cacheManager).isInstanceOf(RedisCacheManager.class);
        MedicineResponse first = service.getById(1L);
        assertThat(service.getById(1L)).isEqualTo(first);
        assertThat(statistics().getPrepareStatementCount()).isEqualTo(1);
        assertThat(redis.hasKey("session11-ex02-test:medicines::1")).isTrue();
        assertThat(redis.getExpire("session11-ex02-test:medicines::1")).isBetween(1L, 3600L);
        service.getById(2L);
        assertThat(statistics().getPrepareStatementCount()).isEqualTo(2);
        cacheManager.getCache("medicines").evict(1L);
        assertThat(service.getById(1L)).isEqualTo(first);
        assertThat(statistics().getPrepareStatementCount()).isEqualTo(3);
    }

    @Test
    void missingMedicineIsNotCached() {
        assertThatThrownBy(() -> service.getById(999L)).isInstanceOf(ResponseStatusException.class);
        assertThatThrownBy(() -> service.getById(999L)).isInstanceOf(ResponseStatusException.class);
        assertThat(statistics().getPrepareStatementCount()).isEqualTo(2);
        assertThat(redis.hasKey("session11-ex02-test:medicines::999")).isFalse();
    }
    @Test
    void updatePriceEvictsOldCacheAndNextReadLoadsNewPrice() {
        MedicineResponse original = service.getById(1L);
        service.getById(2L);
        assertThat(redis.hasKey("session11-ex02-test:medicines::1")).isTrue();
        BigDecimal newPrice = original.price().add(new BigDecimal("500.00"));
        MedicineResponse updated = service.updateMedicine(new MedicineUpdateRequest(1L, newPrice));
        assertThat(updated.price()).isEqualByComparingTo(newPrice);
        assertThat(redis.hasKey("session11-ex02-test:medicines::1")).isFalse();
        assertThat(redis.hasKey("session11-ex02-test:medicines::2")).isTrue();
        statistics().clear();
        MedicineResponse reloaded = service.getById(1L);
        assertThat(reloaded.price()).isEqualByComparingTo(newPrice);
        assertThat(statistics().getPrepareStatementCount()).isEqualTo(1);
        assertThat(redis.hasKey("session11-ex02-test:medicines::1")).isTrue();
        assertThat(redis.getExpire("session11-ex02-test:medicines::1")).isBetween(3590L, 3600L);
        assertThat(service.getById(1L)).isEqualTo(reloaded);
        assertThat(statistics().getPrepareStatementCount()).isEqualTo(1);
    }

    @Test
    void invalidUpdateDoesNotEvictExistingCache() {
        MedicineResponse original = service.getById(1L);
        assertThatThrownBy(() -> service.updateMedicine(new MedicineUpdateRequest(1L, new BigDecimal("-1"))))
                .isInstanceOf(ResponseStatusException.class);
        assertThat(redis.hasKey("session11-ex02-test:medicines::1")).isTrue();
        assertThat(service.getById(1L)).isEqualTo(original);
        assertThat(statistics().getPrepareStatementCount()).isEqualTo(1);
    }
}
