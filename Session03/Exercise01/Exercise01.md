# Bài 1 - Thiết kế kiến trúc phân rã

Hệ thống chia thành ba project Spring Boot chạy riêng. Mỗi project sở hữu database và bảng của mình:

| Service | Database | Thực thể | Trách nhiệm |
| --- | --- | --- | --- |
| Customer Service | `customer_db` | Customer: id, fullName, email, password, address | Quản lý thông tin khách hàng |
| Product Service | `product_db` | Product: id, name, price, stockQuantity, description | Quản lý sản phẩm và tồn kho |
| Order Service | `order_db` | Order: id, customerId, orderDate, totalAmount, status | Quản lý đơn hàng và trạng thái |

`Order.customerId` là ID tham chiếu, không phải khóa ngoại nối sang `customer_db`. Nếu lưu cả đối tượng Customer trong Order, thông tin khách hàng sẽ bị lặp và Order Service phải phụ thuộc vào cấu trúc dữ liệu của Customer Service. Khi khách hàng đổi địa chỉ, hai bên dễ lệch dữ liệu. Chỉ lưu ID giúp Order giữ đúng phần dữ liệu nó sở hữu. Khi cần thông tin khách hàng hiện tại, service gọi API của Customer Service; không đọc trực tiếp database hay import code của service kia.

Ba project dùng package riêng, cổng 8081, 8082, 8083 và ba URL database khác nhau. Chạy `psql -U postgres -f setup.sql` một lần để tạo database; đặt `DB_USER`, `DB_PASSWORD` nếu tài khoản PostgreSQL khác mặc định. Chạy `./gradlew bootRun` (Windows: `.\gradlew.bat bootRun`) trong từng project. Mỗi project tự tạo bảng của mình qua `schema.sql`.

Trường `password` là dữ liệu nội bộ của Customer Service. Khi phát triển chức năng đăng ký thực tế, cần lưu mật khẩu đã băm và không trả trường này qua API.
