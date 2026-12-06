# Bài 2 - Customer Service

Project chạy ở port 8081 và dùng PostgreSQL `customer_db`. Tạo database bằng `psql -U postgres -f setup.sql`, sau đó chạy `.\gradlew.bat bootRun` trong thư mục `customer-service`. Nếu PostgreSQL có tài khoản hoặc mật khẩu khác, đặt biến môi trường `DB_USER` và `DB_PASSWORD`.

API:

| Method | Đường dẫn | Chức năng |
| --- | --- | --- |
| POST | /api/v1/customers/register | Tạo khách hàng, mật khẩu được mã hóa BCrypt |
| GET | /api/v1/customers/{id} | Lấy khách hàng theo ID |
| GET | /api/v1/customers | Danh sách khách hàng |
| PUT | /api/v1/customers/login | Kiểm tra email và mật khẩu |
| PUT | /api/v1/customers/{id} | Cập nhật thông tin và mật khẩu |
| DELETE | /api/v1/customers/{id} | Xóa khách hàng |

Body đăng ký/cập nhật: `{"fullName":"Nguyen Van A","email":"a@example.com","password":"123456"}`. Body đăng nhập: `{"email":"a@example.com","password":"123456"}`. Response khách hàng chỉ có `id`, `fullName`, `email`. Email trùng trả 409; đăng nhập sai trả 401 với message `email or password incorrect`.

Gọi `GET http://localhost:8081/api/v1/customers/99` khi ID 99 chưa tồn tại sẽ nhận HTTP 404:

```json
{
  "timestamp": "2024-03-20T10:30:00",
  "status": 404,
  "error": "Not Found",
  "message": "Khách hàng với ID 99 không tồn tại!"
}
```

Thời gian trong `timestamp` lấy tại lúc phát sinh lỗi nên sẽ khác ví dụ.
