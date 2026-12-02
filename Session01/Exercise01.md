# Bài tập 1: Tầm quan trọng của kiến trúc và thuộc tính chất lượng

## 1. Tại sao cần chọn kiến trúc trước khi bắt đầu dự án?

Theo em, kiến trúc là cách mình sắp xếp các phần của hệ thống và quy định chúng làm việc với nhau như thế nào. Nếu chọn không phù hợp ngay từ đầu, lúc mới làm có thể chưa thấy vấn đề, nhưng khi thêm tính năng hoặc có nhiều người dùng hơn thì việc sửa code, triển khai và mở rộng sẽ khó hơn.

Với một startup, mục tiêu ra mắt sớm là quan trọng, nhưng cũng cần nghĩ đến việc sản phẩm sẽ thay đổi sau khi nhận phản hồi từ người dùng. Vì vậy, em sẽ chọn cách tổ chức đơn giản, dễ triển khai ở giai đoạn đầu và phân chia trách nhiệm rõ ràng để sau này dễ chỉnh sửa. Kiến trúc phù hợp giúp dự án vừa đáp ứng được nhu cầu hiện tại, vừa tránh tốn quá nhiều công sức khi phát triển tiếp.

## 2. Một số loại kiến trúc phần mềm

- Monolithic (đơn khối): Các chức năng nằm trong một ứng dụng và thường được triển khai cùng nhau. Cách này dễ bắt đầu, nhưng khi ứng dụng lớn lên thì việc sửa và kiểm soát ảnh hưởng của thay đổi sẽ khó hơn.
- Layered Architecture (phân tầng): Hệ thống được chia thành các tầng như giao diện, xử lý nghiệp vụ và truy cập dữ liệu. Mỗi tầng phụ trách một việc nên code dễ theo dõi hơn. Một ứng dụng Monolithic cũng có thể được tổ chức theo các tầng.
- Microservices (vi dịch vụ): Hệ thống được chia thành nhiều dịch vụ theo từng chức năng nghiệp vụ. Mỗi dịch vụ có thể triển khai và mở rộng riêng, nhưng việc quản lý giao tiếp và dữ liệu giữa các dịch vụ phức tạp hơn.

## 3. Các thuộc tính chất lượng của phần mềm

- Scalability (khả năng mở rộng): Hệ thống có thể đáp ứng khi lượng người dùng hoặc công việc tăng lên.
- Availability (tính sẵn sàng): Hệ thống có thể hoạt động và phục vụ người dùng khi họ cần.
- Maintainability (khả năng bảo trì): Dễ tìm lỗi, sửa lỗi và bổ sung tính năng.
- Reliability (tính tin cậy): Hệ thống thực hiện đúng chức năng và cho kết quả ổn định.
- Security (tính bảo mật): Dữ liệu được bảo vệ, người không có quyền không thể truy cập tùy ý.
- Resilience (khả năng chịu lỗi): Khi một phần gặp sự cố, hệ thống vẫn có thể tiếp tục hoạt động hoặc phục hồi.
- Deployability (khả năng triển khai): Có thể đưa phiên bản mới lên môi trường sử dụng một cách thuận tiện và an toàn.
