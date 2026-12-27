package com.example.pharmacyservice;

import com.example.pharmacyservice.dto.ImportRequest;
import com.example.pharmacyservice.service.StockService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.connection.RedisConnection;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.listener.ChannelTopic;
import org.springframework.data.redis.listener.RedisMessageListenerContainer;
import org.springframework.web.server.ResponseStatusException;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.nio.charset.StandardCharsets;
import static org.assertj.core.api.Assertions.*;

@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:stock;DB_CLOSE_DELAY=-1",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.datasource.username=sa", "spring.datasource.password="
})
@EnabledIfEnvironmentVariable(named = "RUN_REDIS_TESTS", matches = "true")
class StockPubSubTest {
    @Autowired StockService stockService;
    @Autowired RedisConnectionFactory factory;
    @Autowired ObjectMapper mapper;

    @Test
    void successfulImportIsBroadcastToBothSubscribers() throws Exception {
        var first = new LinkedBlockingQueue<String>();
        var second = new LinkedBlockingQueue<String>();
        RedisMessageListenerContainer one = subscriber(first);
        RedisMessageListenerContainer two = subscriber(second);
        try {
            long original = stockService.getQuantity("Panadol");
            assertThatThrownBy(() -> stockService.importStock(new ImportRequest("Panadol", 0)))
                    .isInstanceOf(ResponseStatusException.class);
            assertThat(first.poll(200, TimeUnit.MILLISECONDS)).isNull();
            assertThat(second.poll(200, TimeUnit.MILLISECONDS)).isNull();
            assertThat(stockService.getQuantity("Panadol")).isEqualTo(original);
            var result = stockService.importStock(new ImportRequest("Panadol", 100));
            assertThat(result.notificationPublished()).isTrue();
            assertThat(result.subscribers()).isGreaterThanOrEqualTo(2);
            assertThat(stockService.getQuantity("Panadol")).isEqualTo(original + 100);
            var expected = mapper.readTree("{\"type\":\"IMPORT\",\"message\":\"Đã nhập 100 hộp Panadol\"}");
            assertThat(mapper.readTree(first.poll(5, TimeUnit.SECONDS))).isEqualTo(expected);
            assertThat(mapper.readTree(second.poll(5, TimeUnit.SECONDS))).isEqualTo(expected);
        } finally {
            one.destroy();
            two.destroy();
        }
    }

    private RedisMessageListenerContainer subscriber(LinkedBlockingQueue<String> queue) {
        RedisMessageListenerContainer container = new RedisMessageListenerContainer();
        container.setConnectionFactory(factory);
        container.addMessageListener((message, pattern) -> queue.add(new String(message.getBody(), StandardCharsets.UTF_8)),
                new ChannelTopic("pharmacy-alerts"));
        container.afterPropertiesSet();
        container.start();
        return container;
    }
}
