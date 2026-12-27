package com.example.orderservice.producer;

import com.example.orderservice.event.OrderCreatedEvent;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

@Service
public class OrderProducer {
    private final KafkaTemplate<String, String> kafka;
    private final ObjectMapper mapper;

    public OrderProducer(KafkaTemplate<String, String> kafka, ObjectMapper mapper) {
        this.kafka = kafka;
        this.mapper = mapper;
    }

    public void sendOrderCreated(OrderCreatedEvent event)
            throws JsonProcessingException, InterruptedException, ExecutionException, TimeoutException {
        String json = mapper.writeValueAsString(event);
        // Cùng productId vào cùng partition, chỉ chờ broker xác nhận, không chờ consumer.
        kafka.send("order-events", event.productId().toString(), json).get(10, TimeUnit.SECONDS);
    }
}
