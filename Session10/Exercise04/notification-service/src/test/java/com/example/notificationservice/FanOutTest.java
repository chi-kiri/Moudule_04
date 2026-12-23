package com.example.notificationservice;

import com.example.notificationservice.event.OrderEvent;
import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.config.KafkaListenerEndpointRegistry;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.kafka.test.utils.ContainerTestUtils;
import org.springframework.test.annotation.DirtiesContext;

import static org.junit.jupiter.api.Assertions.*;
import static org.awaitility.Awaitility.await;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE, properties = {
    "spring.kafka.producer.key-serializer=org.apache.kafka.common.serialization.StringSerializer",
    "spring.kafka.producer.value-serializer=org.springframework.kafka.support.serializer.JsonSerializer",
    "spring.kafka.producer.properties[spring.json.add.type.headers]=false"})
@EmbeddedKafka(kraft = true, partitions = 3, topics = "medicine-stock-events",
    bootstrapServersProperty = "spring.kafka.bootstrap-servers")
@Import(FanOutTest.ProbeConfiguration.class)
@ExtendWith(OutputCaptureExtension.class)
@DirtiesContext
class FanOutTest {
    @Autowired KafkaTemplate<String, OrderEvent> kafka;
    @Autowired KafkaListenerEndpointRegistry registry;
    @Autowired InventoryGroupProbe inventoryProbe;

    @Test
    void sameEventReachesInventoryGroupAndNotificationGroup(CapturedOutput output) throws Exception {
        ContainerTestUtils.waitForAssignment(registry.getListenerContainer("invoice-listener"), 3);
        ContainerTestUtils.waitForAssignment(registry.getListenerContainer("inventory-probe"), 3);
        var event = new OrderEvent("fanout-order-1", 1L, 2,
            Instant.parse("2026-12-23T10:00:00Z"));

        kafka.send("medicine-stock-events", "1", event).get(10, TimeUnit.SECONDS);

        assertEquals(event, inventoryProbe.events.poll(10, TimeUnit.SECONDS));
        await().atMost(Duration.ofSeconds(10)).untilAsserted(() ->
            assertTrue(output.getOut().contains(
                "Hóa đơn cho đơn hàng fanout-order-1 đã được gửi tới khách hàng")));
    }

    @TestConfiguration
    static class ProbeConfiguration {
        @Bean
        InventoryGroupProbe inventoryGroupProbe() {
            return new InventoryGroupProbe();
        }
    }

    // Probe kiểm tra fan-out theo group, không thay thế test cập nhật PostgreSQL của Inventory Service.
    static class InventoryGroupProbe {
        final ArrayBlockingQueue<OrderEvent> events = new ArrayBlockingQueue<>(10);

        @KafkaListener(id = "inventory-probe", topics = "medicine-stock-events",
            groupId = "inventory-group")
        public void consume(OrderEvent event) {
            events.add(event);
        }
    }
}
