# Bài 3 - Product Service

Project chạy cổng 8082, dùng PostgreSQL `product_db`. Tạo database bằng `psql -U postgres -f setup.sql`, rồi chạy `.\gradlew.bat bootRun` trong thư mục `product-service`. Nếu cần, đặt `DB_USER` và `DB_PASSWORD` theo tài khoản PostgreSQL của máy.

| Method | Đường dẫn | Chức năng |
| --- | --- | --- |
| POST | /api/v1/products | Tạo sản phẩm |
| GET | /api/v1/products/{id} | Lấy chi tiết sản phẩm |
| GET | /api/v1/products | Lấy tất cả sản phẩm |

Thử POST `http://localhost:8082/api/v1/products` với body:

```json
{"name":"Bàn phím","price":-500,"stockQuantity":5}
```

`@Valid` kiểm tra `ProductRequestDTO` trước khi Controller gọi Service. Giá âm bị từ chối với HTTP 400 và không được lưu:

```json
{
  "timestamp": "2024-03-20T10:30:00",
  "status": 400,
  "error": "Bad Request",
  "message": "price: Giá phải lớn hơn 0"
}
```

`timestamp` là thời điểm thực tế của lỗi. Tên không được trống, giá tối thiểu 1 và tồn kho tối thiểu 0; nếu thiếu `price` hoặc `stockQuantity` cũng nhận lỗi 400.
