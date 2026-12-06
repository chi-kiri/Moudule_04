# Bài tập 4: Chuẩn hóa API Error Response

Project Order Service dùng PostgreSQL. Khi khởi động, Spring Boot tạo bảng `orders` và thêm đơn hàng mẫu ID 1.

## Chạy trên Windows

1. Trong thư mục bài tập, chạy `psql -U postgres -f setup.sql` để tạo `order_db` và tài khoản `order_service`.
2. Trong thư mục project, chạy `.\gradlew.bat test`. Bài test đọc PostgreSQL thật và kiểm tra phản hồi 404 với một ID không tồn tại.
3. Chạy `.\gradlew.bat bootRun`.
4. Gọi `curl.exe -i http://localhost:8083/api/v1/orders/1` để xem đơn hàng mẫu.
5. Gọi `curl.exe -i http://localhost:8083/api/v1/orders/999` để kiểm tra lỗi 404.

ID 999 không có trong dữ liệu mẫu. Có thể xác nhận trực tiếp bằng `SELECT * FROM orders WHERE id = 999;` trên `order_db`.

Phản hồi khi không tìm thấy đơn hàng:

```json
{
  "timestamp": "2024-03-20T10:00:00",
  "status": 404,
  "error": "Not Found",
  "message": "Order với ID 999 không tồn tại trên hệ thống!"
}
```

Giá trị `timestamp` thực tế là thời điểm phát sinh lỗi. Mật khẩu PostgreSQL trong bài chỉ dùng cho dữ liệu mẫu trên máy cá nhân.
