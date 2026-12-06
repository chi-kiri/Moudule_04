# Bài tập 3: Database riêng cho từng service

Hai project Spring Boot dùng chung máy chủ PostgreSQL nhưng kết nối đến hai database và hai tài khoản khác nhau. Mỗi project tự tạo bảng và dữ liệu mẫu khi khởi động.

## Chạy trên Windows

1. Cài PostgreSQL và chạy `psql -U postgres -f setup.sql` tại thư mục bài tập. Tài khoản `postgres` cần quyền tạo role và database.
2. Mở terminal trong `user-service`, chạy `.\gradlew.bat bootRun`.
3. Mở terminal khác trong `inventory-service`, chạy `.\gradlew.bat bootRun`.

Mật khẩu trong `setup.sql` và `application.properties` là dữ liệu mẫu để chạy ở máy cá nhân.

## Kiểm tra

| API | Kết quả |
|---|---|
| `GET http://localhost:8081/api/v1/users` | Dữ liệu từ bảng `users` trong `user_db` |
| `GET http://localhost:8082/api/v1/products` | Dữ liệu từ bảng `products` trong `inventory_db` |
| `GET http://localhost:8081/api/v1/users/db-check` | `{"database":"user_db","username":"user_service"}` |
| `GET http://localhost:8082/api/v1/products/db-check` | `{"database":"inventory_db","username":"inventory_service"}` |

Hai kết quả `db-check` được lấy bằng `current_database()` và `current_user` trên chính kết nối JDBC của từng service. Để kiểm tra trực tiếp trên PostgreSQL, dùng tài khoản quản trị chạy:

```sql
SELECT datname, usename, count(*)
FROM pg_stat_activity
WHERE datname IN ('user_db', 'inventory_db')
GROUP BY datname, usename;
```

Mỗi service có pool kết nối riêng. Nếu cả hai database ở cùng một PostgreSQL server thì sự cố toàn server vẫn ảnh hưởng cả hai.
