package com.example.notificationservice.service;

import com.example.notificationservice.event.OrderEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class InvoiceNotificationService {
    private static final Logger log = LoggerFactory.getLogger(InvoiceNotificationService.class);

    public void notifyCustomer(OrderEvent event) {
        // Mô phỏng gửi hóa đơn bằng log theo yêu cầu bài tập.
        log.info("Hóa đơn cho đơn hàng {} đã được gửi tới khách hàng", event.orderId());
    }
}
