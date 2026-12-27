package com.example.inventoryservice.consumer;

import com.example.inventoryservice.event.OrderCreatedEvent;
import com.example.inventoryservice.service.InventoryService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class OrderInventoryConsumer {
    private final ObjectMapper mapper;
    private final InventoryService inventoryService;

    public OrderInventoryConsumer(ObjectMapper mapper, InventoryService inventoryService) {
        this.mapper = mapper;
        this.inventoryService = inventoryService;
    }

    @KafkaListener(topics = "order-events", groupId = "${spring.kafka.consumer.group-id}")
    public void onOrderCreated(String json) throws JsonProcessingException {
        inventoryService.processOrder(mapper.readValue(json, OrderCreatedEvent.class));
    }
}
