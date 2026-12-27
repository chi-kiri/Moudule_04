package com.example.emailservice.consumer;

import com.example.emailservice.event.OrderCreatedEvent;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class OrderEmailConsumer {
    private static final Logger log = LoggerFactory.getLogger(OrderEmailConsumer.class);
    private final ObjectMapper mapper;
    private final JavaMailSender mailSender;
    private final String from;

    public OrderEmailConsumer(ObjectMapper mapper, JavaMailSender mailSender, @Value("${app.mail.from}") String from) {
        this.mapper = mapper;
        this.mailSender = mailSender;
        this.from = from;
    }

    @KafkaListener(topics = "order-events", groupId = "${spring.kafka.consumer.group-id}")
    public void onOrderCreated(String json) throws JsonProcessingException {
        OrderCreatedEvent event = mapper.readValue(json, OrderCreatedEvent.class);
        SimpleMailMessage mail = new SimpleMailMessage();
        mail.setFrom(from);
        mail.setTo(event.email());
        mail.setSubject("Xác nhận đã tiếp nhận đơn hàng " + event.orderId());
        mail.setText("Đơn hàng " + event.orderId() + " đã được tiếp nhận. Bạn sẽ được thông báo khi xử lý xong.");
        mailSender.send(mail);
        log.info("Đã gửi email cho đơn {}", event.orderId());
    }
}
