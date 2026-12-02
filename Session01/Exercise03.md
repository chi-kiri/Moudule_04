# Bài tập 3: Tư duy thiết kế theo Domain (DDD)

## Ưu điểm

- DDD giúp nhóm tìm hiểu nghiệp vụ trước khi viết code, nhờ đó các chức năng phản ánh đúng cách doanh nghiệp hoạt động.
- Ubiquitous Language tạo ra cách gọi thống nhất giữa lập trình viên và người làm nghiệp vụ, tránh hiểu sai yêu cầu.
- Bounded Context giúp xác định ranh giới của từng phần nghiệp vụ, giảm tình trạng code của nhiều phần bị trộn lẫn.
- Nhóm có thể tập trung nhiều công sức hơn vào phần nghiệp vụ cốt lõi, nơi tạo ra giá trị riêng cho doanh nghiệp.

## Khó khăn

- Cần thời gian trao đổi với người hiểu nghiệp vụ để xây dựng mô hình đúng; không thể chỉ nhìn vào code cũ rồi tách ngay.
- Các khái niệm như Bounded Context, Entity và Aggregate cần thời gian học và thống nhất cách áp dụng trong nhóm.
- Nếu áp dụng DDD cho mọi chức năng, kể cả phần rất đơn giản, hệ thống có thể trở nên cồng kềnh.

Với dự án trong đề, em sẽ bắt đầu bằng việc tìm ra những phần nghiệp vụ quan trọng và đang khó thay đổi nhất, rồi áp dụng DDD để làm rõ mô hình và ranh giới ở các phần đó. DDD giúp xử lý nguyên nhân khiến code rối, nhưng không tự động làm code cũ trở nên gọn hơn nếu nhóm chưa hiểu nghiệp vụ.
