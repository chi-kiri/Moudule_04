package com.example.pharmacyservice.producer;

import com.example.pharmacyservice.dto.OrderRequestDTO;
import com.example.pharmacyservice.dto.OrderResponseDTO;
import com.example.pharmacyservice.event.OrderEvent;
import com.example.pharmacyservice.exception.EventPublishException;
import java.time.Instant;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.clients.producer.RecordMetadata;
import org.apache.kafka.common.TopicPartition;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.kafka.support.serializer.JsonSerializer;
import com.fasterxml.jackson.databind.ObjectMapper;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class OrderProducerTest {
    @Test
    void usesMedicineKeyAndWaitsForBrokerAcknowledgement() {
        KafkaTemplate<String, OrderEvent> template = mock(KafkaTemplate.class);
        CompletableFuture<SendResult<String, OrderEvent>> broker = new CompletableFuture<>();
        when(template.send(eq(OrderProducer.TOPIC), eq("17"), any(OrderEvent.class)))
            .thenReturn(broker);

        CompletableFuture<OrderResponseDTO> response = new OrderProducer(template)
            .sendOrder(new OrderRequestDTO(17L, 2));
        assertFalse(response.isDone());
        var event = ArgumentCaptor.forClass(OrderEvent.class);
        verify(template).send(eq(OrderProducer.TOPIC), eq("17"), event.capture());
        assertEquals(17L, event.getValue().medicineId());
        assertEquals(2, event.getValue().quantity());
        assertNotNull(event.getValue().orderId());
        assertNotNull(event.getValue().timestamp());

        var metadata = new RecordMetadata(new TopicPartition(OrderProducer.TOPIC, 2),
            7L, 0, 0L, 1, 1);
        broker.complete(new SendResult<>(
            new ProducerRecord<>(OrderProducer.TOPIC, "17", event.getValue()), metadata));
        assertEquals(2, response.join().partition());
        assertEquals(7L, response.join().offset());
    }

    @Test
    void asynchronousBrokerFailureDoesNotProduceSuccessResponse() {
        KafkaTemplate<String, OrderEvent> template = mock(KafkaTemplate.class);
        when(template.send(eq(OrderProducer.TOPIC), eq("1"), any(OrderEvent.class)))
            .thenReturn(CompletableFuture.failedFuture(
                new org.apache.kafka.common.errors.TimeoutException("Broker unavailable")));
        var response = new OrderProducer(template).sendOrder(new OrderRequestDTO(1L, 1));
        var exception = assertThrows(CompletionException.class, response::join);
        assertInstanceOf(EventPublishException.class, exception.getCause());
    }

    @Test
    void serializesAllFourEventFieldsAsJson() throws Exception {
        OrderEvent event = new OrderEvent("order-1", 17L, 2,
            Instant.parse("2026-12-23T10:00:00Z"));
        try (JsonSerializer<OrderEvent> serializer = new JsonSerializer<>()) {
            byte[] bytes = serializer.serialize(OrderProducer.TOPIC, event);
            var json = new ObjectMapper().readTree(bytes);
            assertEquals("order-1", json.get("orderId").asText());
            assertEquals(17L, json.get("medicineId").asLong());
            assertEquals(2, json.get("quantity").asInt());
            assertNotNull(json.get("timestamp"));
        }
    }
}
