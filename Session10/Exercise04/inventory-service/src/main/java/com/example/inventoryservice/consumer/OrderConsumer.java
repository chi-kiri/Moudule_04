package com.example.inventoryservice.consumer;

import com.example.inventoryservice.event.OrderEvent;
import com.example.inventoryservice.service.InventoryService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class OrderConsumer {
    private static final Logger log = LoggerFactory.getLogger(OrderConsumer.class);
    private final InventoryService inventoryService;

    public OrderConsumer(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    @KafkaListener(topics = "medicine-stock-events",
        groupId = "${spring.kafka.consumer.group-id}")
    public void consume(OrderEvent event) {
        log.info("Nhận OrderEvent: orderId={}, medicineId={}, quantity={}",
            event.orderId(), event.medicineId(), event.quantity());
        if (inventoryService.process(event)) {
            log.info("Thêm mới đơn hàng thành công và đã trừ kho: orderId={}", event.orderId());
        } else {
            log.info("Bỏ qua sự kiện đã xử lý: orderId={}", event.orderId());
        }
    }
}
