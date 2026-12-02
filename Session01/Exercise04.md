# Bài tập 4: Phân rã Shopee theo khả năng kinh doanh

Em chia hệ thống thành các module sau:

| Module | Trách nhiệm |
|---|---|
| Account Service | Quản lý tài khoản, đăng nhập và thông tin người mua. |
| Seller Service | Quản lý thông tin và trạng thái hoạt động của gian hàng. |
| Product Service | Quản lý sản phẩm, mô tả và giá bán do người bán đăng. |
| Cart Service | Lưu các sản phẩm người mua chọn trước khi đặt hàng. |
| Order Service | Tạo đơn hàng, lưu thông tin mua hàng và xử lý yêu cầu hủy đơn. |
| Inventory Service | Theo dõi số lượng hàng còn lại và giữ hàng cho đơn đã đặt. |
| Payment Service | Xử lý thanh toán và hoàn tiền; trả kết quả cho đơn hàng. |
| Shipping Service | Quản lý giao hàng, đơn vị vận chuyển và trạng thái vận chuyển. |

Mỗi module phụ trách dữ liệu và quy tắc nghiệp vụ của phần mình. Chẳng hạn, Order Service lưu đơn hàng và nhận kết quả thanh toán, còn việc thu tiền thuộc về Payment Service.
