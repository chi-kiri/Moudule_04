# Bài 4 - Order Service

Project dùng database PostgreSQL `order_db`, chạy ở cổng 8083. Tạo database bằng `psql -U postgres -f setup.sql`, rồi chạy `.\gradlew.bat bootRun` trong thư mục `order-service`. Đặt `DB_USER`, `DB_PASSWORD` nếu tài khoản PostgreSQL của máy khác mặc định.

- `POST /api/v1/orders`: body `{"customerId":1,"productId":2,"quantity":3}`. Giá sản phẩm được giả lập cố định 100000.00, nên `totalAmount` trong ví dụ là 300000.00. API trả 201 và dữ liệu đơn hàng.
- `GET /api/v1/orders/{id}`: trả dữ liệu đơn hàng đã lưu, hoặc 404 nếu ID không tồn tại.
- `quantity <= 0`: trả 400 dạng `ApiResponseError`, ví dụ `{"timestamp":"2024-03-20T10:30:00","status":400,"error":"Bad Request","message":"quantity: quantity phải lớn hơn 0"}`. Timestamp thực tế là thời điểm lỗi.
- Nếu thao tác lưu gặp lỗi database lúc ứng dụng đang chạy: trả 500 cùng bốn trường, không trả chi tiết nội bộ của database.

`Order` chỉ lưu `customerId` và `productId` kiểu `Long`. Customer và Product thuộc hai database khác do service khác quản lý, nên không dùng `@JoinColumn`, `@ManyToOne` hoặc khóa ngoại vật lý sang bảng của họ. Khi cần giá thực tế, Order Service sẽ gọi API Product Service hoặc nhận sự kiện, thay vì truy cập trực tiếp database hay import code của Product Service. Bài tập hiện chỉ giả lập giá để tập trung vào ranh giới dữ liệu.
