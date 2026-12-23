package com.example.notificationservice.consumer;

import com.example.notificationservice.event.OrderEvent;
import com.example.notificationservice.service.InvoiceNotificationService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class OrderNotificationConsumer {
    private final InvoiceNotificationService notificationService;

    public OrderNotificationConsumer(InvoiceNotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @KafkaListener(id = "invoice-listener", topics = "medicine-stock-events",
        groupId = "${spring.kafka.consumer.group-id}")
    public void consume(OrderEvent event) {
        notificationService.notifyCustomer(event);
    }
}
