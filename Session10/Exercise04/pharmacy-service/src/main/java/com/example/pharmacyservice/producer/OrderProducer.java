package com.example.pharmacyservice.producer;

import com.example.pharmacyservice.dto.OrderRequestDTO;
import com.example.pharmacyservice.dto.OrderResponseDTO;
import com.example.pharmacyservice.event.OrderEvent;
import com.example.pharmacyservice.exception.EventPublishException;
import java.time.Instant;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class OrderProducer {
    public static final String TOPIC = "medicine-stock-events";
    private static final Logger log = LoggerFactory.getLogger(OrderProducer.class);
    private final KafkaTemplate<String, OrderEvent> kafkaTemplate;

    public OrderProducer(KafkaTemplate<String, OrderEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public CompletableFuture<OrderResponseDTO> sendOrder(OrderRequestDTO request) {
        OrderEvent event = new OrderEvent(UUID.randomUUID().toString(),
            request.medicineId(), request.quantity(), Instant.now());
        String key = event.medicineId().toString();
        try {
            return kafkaTemplate.send(TOPIC, key, event).handle((result, error) -> {
                if (error != null) {
                    log.error("Chưa xác nhận gửi orderId={}", event.orderId(), error);
                    throw new EventPublishException(error);
                }
                var metadata = result.getRecordMetadata();
                log.info("Đã gửi orderId={}, key={}, topic={}, partition={}, offset={}",
                    event.orderId(), key, metadata.topic(), metadata.partition(), metadata.offset());
                return new OrderResponseDTO("Đã gửi thông tin thanh toán thành công",
                    event, metadata.topic(), metadata.partition(), metadata.offset());
            });
        } catch (org.springframework.kafka.KafkaException exception) {
            return CompletableFuture.failedFuture(new EventPublishException(exception));
        } catch (org.apache.kafka.common.KafkaException exception) {
            return CompletableFuture.failedFuture(new EventPublishException(exception));
        }
    }
}
