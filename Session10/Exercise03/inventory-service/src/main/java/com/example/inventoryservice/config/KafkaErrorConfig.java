package com.example.inventoryservice.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.listener.CommonContainerStoppingErrorHandler;

@Configuration
public class KafkaErrorConfig {
    // Dừng listener khi DB hoặc sự kiện lỗi, giữ offset để không bỏ qua đơn hàng.
    @Bean
    public CommonContainerStoppingErrorHandler kafkaErrorHandler() {
        return new CommonContainerStoppingErrorHandler();
    }
}
