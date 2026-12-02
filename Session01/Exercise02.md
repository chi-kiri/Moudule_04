# Bài tập 2: Cân nhắc bài toán đánh đổi với Microservices

## Ưu điểm

- Có thể mở rộng riêng dịch vụ đang quá tải thay vì mở rộng cả ứng dụng.
- Mỗi nhóm có thể phát triển và triển khai dịch vụ của mình tương đối độc lập.
- Từng dịch vụ có thể chọn công nghệ phù hợp với công việc của nó.
- Khi một dịch vụ gặp lỗi, các chức năng khác có thể vẫn hoạt động nếu hệ thống được thiết kế để chịu lỗi.

## Nhược điểm và thách thức

- Các dịch vụ gọi nhau qua mạng nên có thêm độ trễ và nguy cơ mất kết nối.
- Dữ liệu nằm ở nhiều dịch vụ, việc giữ thông tin nhất quán khó hơn.
- Cần theo dõi log, xử lý lỗi và triển khai nhiều dịch vụ, làm tăng công sức vận hành.
- Việc kiểm thử một luồng nghiệp vụ đi qua nhiều dịch vụ cũng phức tạp hơn.

Em sẽ không đề xuất đập đi xây lại toàn bộ hệ thống chỉ vì Microservices đang phổ biến. Doanh nghiệp nên xem hệ thống cũ đang gặp khó khăn ở đâu, có thật sự cần mở rộng từng phần hay triển khai độc lập không, và đội ngũ có đủ khả năng vận hành hay không. Nếu chỉ một vài phần có vấn đề, có thể cải thiện hoặc tách dần những phần đó trước.
