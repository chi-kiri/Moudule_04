package com.example.productservice;

import com.example.productservice.dto.ProductUpdateRequest;
import com.example.productservice.dto.ProductResponse;
import com.example.productservice.service.ProductService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.EntityManagerFactory;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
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

@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:products;DB_CLOSE_DELAY=-1",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.datasource.username=sa", "spring.datasource.password=",
    "spring.cache.redis.key-prefix=session12-ex01-test:",
    "spring.jpa.properties.hibernate.generate_statistics=true"
})
@EnabledIfEnvironmentVariable(named = "RUN_REDIS_TESTS", matches = "true")
class ProductCacheTest {
    private static final String KEY = "session12-ex01-test:products::1";
    @Autowired ProductService service;
    @Autowired CacheManager manager;
    @Autowired StringRedisTemplate redis;
    @Autowired ObjectMapper mapper;
    @Autowired EntityManagerFactory emf;

    private Statistics stats() {
        return emf.unwrap(SessionFactory.class).getStatistics();
    }

    @BeforeEach
    void resetCache() {
        redis.delete(KEY);
        redis.delete("session12-ex01-test:products::2");
        redis.delete("session12-ex01-test:products::999");
        stats().clear();
    }

    @Test
    void secondReadUsesRedisJsonWithThirtyMinuteTtl() throws Exception {
        assertThat(manager).isInstanceOf(RedisCacheManager.class);
        var first = service.getProduct(1L);
        assertThat(service.getProduct(1L)).isEqualTo(first);
        assertThat(stats().getPrepareStatementCount()).isEqualTo(1);
        String json = redis.opsForValue().get(KEY);
        assertThat(mapper.readValue(json, ProductResponse.class)).isEqualTo(first);
        assertThat(redis.getExpire(KEY)).isBetween(1790L, 1800L);
    }

    @Test
    void updateEvictsOnlyChangedProductAndReloadsNewData() {
        service.getProduct(1L);
        service.getProduct(2L);
        var update = new ProductUpdateRequest("Tai nghe Pro", "Mô tả mới", "/images/new.jpg");
        var updated = service.updateProduct(1L, update);
        assertThat(redis.hasKey(KEY)).isFalse();
        assertThat(redis.hasKey("session12-ex01-test:products::2")).isTrue();
        stats().clear();
        assertThat(service.getProduct(1L)).isEqualTo(updated);
        assertThat(stats().getPrepareStatementCount()).isEqualTo(1);
        assertThat(service.getProduct(1L)).isEqualTo(updated);
        assertThat(stats().getPrepareStatementCount()).isEqualTo(1);
        assertThat(redis.getExpire(KEY)).isBetween(1790L, 1800L);
    }

    @Test
    void invalidUpdateKeepsCacheAndMissingProductIsNotCached() {
        var first = service.getProduct(1L);
        assertThatThrownBy(() -> service.updateProduct(1L, new ProductUpdateRequest("", "Mô tả", "/image.jpg")))
                .isInstanceOf(ResponseStatusException.class);
        assertThat(redis.hasKey(KEY)).isTrue();
        assertThat(service.getProduct(1L)).isEqualTo(first);
        assertThat(stats().getPrepareStatementCount()).isEqualTo(1);
        assertThatThrownBy(() -> service.getProduct(999L)).isInstanceOf(ResponseStatusException.class);
        assertThat(redis.hasKey("session12-ex01-test:products::999")).isFalse();
    }
}
