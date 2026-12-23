package com.example.pharmacyservice.exception;

public class EventPublishException extends RuntimeException {
    public EventPublishException(Throwable cause) {
        super("Chưa xác nhận được việc gửi thông tin thanh toán. Vui lòng kiểm tra lại trạng thái đơn hàng", cause);
    }
}
