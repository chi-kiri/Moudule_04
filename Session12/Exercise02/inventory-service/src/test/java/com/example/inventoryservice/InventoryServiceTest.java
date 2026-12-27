package com.example.inventoryservice;

import com.example.inventoryservice.event.OrderCreatedEvent;
import com.example.inventoryservice.service.InventoryService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import static org.assertj.core.api.Assertions.*;

@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:inventory;DB_CLOSE_DELAY=-1",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.datasource.username=sa", "spring.datasource.password=",
    "spring.kafka.listener.auto-startup=false"
})
class InventoryServiceTest {
    @Autowired InventoryService inventory;

    @Test
    void sameOrderOnlyDeductsStockOnce() {
        int before = (Integer) inventory.getStock(1L).get("quantity");
        var event = new OrderCreatedEvent("duplicate-test", 1L, 2, "customer@example.test");
        inventory.processOrder(event);
        inventory.processOrder(event);
        assertThat(inventory.getStock(1L).get("quantity")).isEqualTo(before - 2);
        assertThat(inventory.getProcessedOrder(event.orderId()).get("status")).isEqualTo("DEDUCTED");
    }

    @Test
    void insufficientStockDoesNotBecomeNegative() {
        int before = (Integer) inventory.getStock(2L).get("quantity");
        var event = new OrderCreatedEvent("insufficient-test", 2L, before + 1, "customer@example.test");
        inventory.processOrder(event);
        assertThat(inventory.getStock(2L).get("quantity")).isEqualTo(before);
        assertThat(inventory.getProcessedOrder(event.orderId()).get("status")).isEqualTo("REJECTED");
    }
}
