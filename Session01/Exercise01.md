# Bài tập 1: Tầm quan trọng của kiến trúc và thuộc tính chất lượng

## 1. Tại sao cần chọn kiến trúc trước khi bắt đầu dự án?

Kiến trúc xác định cách tổ chức các thành phần, cách chúng giao tiếp và các nguyên tắc để phát triển hệ thống. Những quyết định này ảnh hưởng đến tốc độ xây dựng sản phẩm, khả năng sửa đổi, triển khai và mở rộng về sau. Nếu chọn cách tổ chức không phù hợp, khi số người dùng hoặc tính năng tăng lên, nhóm phát triển có thể phải sửa nhiều phần cùng lúc hoặc tốn công xây dựng lại hệ thống.

Với startup cần ra mắt nhanh, nên ưu tiên kiến trúc đủ đơn giản để phát triển và triển khai, đồng thời tách rõ trách nhiệm giữa các phần để dễ điều chỉnh sau này. Việc chọn kiến trúc là cân nhắc giữa nhu cầu hiện tại, nguồn lực của nhóm và mục tiêu phát triển lâu dài.

## 2. Các loại kiến trúc phần mềm

1. Monolithic (đơn khối): Các chức năng được phát triển và triển khai trong một ứng dụng. Dễ bắt đầu và triển khai, nhưng có thể khó bảo trì khi hệ thống quá lớn.
2. Layered Architecture (phân tầng): Chia hệ thống thành các tầng như giao diện, xử lý nghiệp vụ và truy cập dữ liệu. Mỗi tầng có trách nhiệm riêng, giúp code dễ hiểu và bảo trì.
3. Microservices (vi dịch vụ): Chia hệ thống thành các dịch vụ theo chức năng nghiệp vụ, có thể triển khai và mở rộng độc lập. Đổi lại, việc giao tiếp, giám sát và quản lý dữ liệu giữa các dịch vụ phức tạp hơn.

Một ứng dụng đơn khối vẫn có thể được tổ chức theo kiến trúc phân tầng; hai cách mô tả này không loại trừ nhau.

## 3. Các thuộc tính chất lượng của phần mềm

- Scalability (khả năng mở rộng): Khả năng đáp ứng khi số người dùng hoặc khối lượng công việc tăng lên.
- Availability (tính sẵn sàng): Khả năng hệ thống duy trì hoạt động và phục vụ người dùng khi cần.
- Maintainability (khả năng bảo trì): Mức độ dễ dàng khi tìm lỗi, sửa lỗi và thêm tính năng.
- Reliability (tính tin cậy): Khả năng hệ thống thực hiện đúng chức năng một cách ổn định trong điều kiện đã xác định.
- Security (tính bảo mật): Khả năng bảo vệ dữ liệu và ngăn truy cập trái phép.
- Deployability (khả năng triển khai): Mức độ dễ dàng và an toàn khi đưa phiên bản mới vào sử dụng.
- Resilience (khả năng chịu lỗi): Khả năng tiếp tục phục vụ hoặc phục hồi khi một bộ phận gặp sự cố.

## Kết luận

Kiến trúc phù hợp giúp startup ra mắt sản phẩm đúng thời điểm, dễ thay đổi theo phản hồi của người dùng và đáp ứng nhu cầu phát triển sau này. Không có một kiến trúc tốt nhất cho mọi dự án: cần ưu tiên những thuộc tính chất lượng quan trọng nhất trong từng giai đoạn và chấp nhận các đánh đổi tương ứng.
