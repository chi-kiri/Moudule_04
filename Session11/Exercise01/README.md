# Session 11 – Bài 1: Caching danh mục thuốc bằng Redis

## 1. Thành phần

- Java 21, Spring Boot 3.2.12, Gradle Wrapper 8.12.1.
- PostgreSQL 17 lưu bảng `medicines` với hai thuốc mẫu.
- Redis 7.4 lưu cache; `spring.cache.type=redis` chọn cache provider.
- `@EnableCaching` bật cache; service dùng đúng `@Cacheable(value = "medicines", key = "#id")`.
- Cache dùng JDK serialization (byte array), nên DTO `MedicineResponse` implements `Serializable`.
- Cache hết hạn sau 10 phút. Đây là API chỉ đọc; nếu thêm sửa/xóa thuốc sau này cần vô hiệu hóa hoặc cập nhật cache.

## 2. Khởi chạy

Cần JDK 21 và Docker với Docker Compose. Mở terminal trong thư mục chứa README này:

```bash
docker compose up -d --wait
cd pharmacy-service
./gradlew bootRun
```

Windows PowerShell dùng `./gradlew.bat bootRun`. Nếu Linux báo permission denied, chạy `chmod +x gradlew`.
Lần đầu Gradle cần mạng để tải dependencies. Không cần cài Gradle riêng.

Ứng dụng chạy tại `http://localhost:8080`. PostgreSQL dùng cổng host 5434 để tránh trùng PostgreSQL đã cài trên máy; Redis dùng 6379. Nếu cổng bận, sửa port Compose và cấu hình tương ứng. Có thể đặt `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `REDIS_HOST`, `REDIS_PORT`, `SERVER_PORT` qua biến môi trường.

## 3. Kiểm chứng lần 1 và lần 2

Mở terminal thứ hai, vẫn tại thư mục chứa README. Chỉ xóa key của thuốc số 1 để bắt đầu phép thử:

```bash
docker compose exec redis redis-cli DEL medicines::1
```

Gọi lần 1 bằng Postman hoặc lệnh sau (Windows dùng `curl.exe`):

```bash
curl -sS -w '\nHTTP %{http_code} | total=%{time_total}s\n' http://localhost:8080/api/medicines/1
```

Kết quả:

```json
{"id":1,"name":"Paracetamol 500mg","unit":"Viên","price":2000.00}
```

Log ứng dụng xuất hiện `CACHE MISS: truy vấn database cho medicine id=1` và SQL `select ... from medicines ... where ... id=?`.
Đây là Redis cache miss: Spring chạy hàm service để lấy thuốc từ database và lưu kết quả vào Redis.

Chạy lại **cùng lệnh, cùng id**, trước khi cache hết hạn. Response giống lần đầu; log không xuất hiện thêm `CACHE MISS` và SQL SELECT cho thuốc đó. Spring trả DTO từ Redis, bỏ qua thân hàm service.

Có thể mở `requests.http` để gọi các API tương tự. SQL tạo bảng và thêm dữ liệu khi khởi động là bình thường; chỉ so sánh SQL SELECT phát sinh khi gọi API.

## 4. Kiểm tra dữ liệu trong Redis

```bash
docker compose exec redis redis-cli EXISTS medicines::1
docker compose exec redis redis-cli TYPE medicines::1
docker compose exec redis redis-cli TTL medicines::1
docker compose exec redis redis-cli STRLEN medicines::1
```

Mong đợi: EXISTS = 1, TYPE = string, TTL còn khoảng 1–600 giây và STRLEN lớn hơn 0. Redis string chứa byte array đã serialize; dùng GET sẽ thấy dữ liệu nhị phân, không phải JSON dễ đọc. JSON là định dạng HTTP response.

Thử thuốc số 2: lần đầu truy vấn database vì đó là key khác. Thuốc 999 trả 404, không được cache. Xóa `medicines::1` rồi gọi lại sẽ có SQL SELECT trở lại.

Cache hit chỉ xảy ra khi key còn tồn tại. Hết TTL, bị xóa hoặc Redis khởi động lại có thể khiến lần gọi tiếp theo truy vấn database. Controller gọi bean service riêng để annotation được xử lý qua Spring proxy.

## 5. Đo mốc dưới 10 ms

`time_total` là giây: `0.008` tương đương 8 ms. Ghi lại số đo thật khi chạy trên máy; đo vài lần cùng id sau lần đầu. Thời gian HTTP còn gồm mạng, kết nối, JVM và tải máy nên cache không đảm bảo mọi request đều dưới 10 ms. Không có SQL SELECT mới là dấu hiệu trực tiếp database không bị gọi lại.

Ảnh nộp bài nên có: response lần 1 + log SELECT; response lần 2 + thời gian phản hồi và không có SELECT mới; kết quả kiểm tra key Redis.

## 6. Kiểm thử tự động

Test serialization không cần Redis:

```bash
cd pharmacy-service
./gradlew test
```

Hai test tích hợp chỉ chạy khi bật `RUN_REDIS_TESTS=true`, dùng **Redis thật**, và H2 thay PostgreSQL trong test. Chúng kiểm tra: cùng id chỉ thực thi SQL một lần, id khác gọi database, xóa cache sẽ truy vấn lại, TTL được đặt và lỗi 404 không bị cache. Prefix test riêng không đụng cache chạy tay.

Linux/macOS (Redis Compose phải đang chạy):

```bash
RUN_REDIS_TESTS=true ./gradlew test --rerun-tasks
```

Windows PowerShell:

```powershell
$env:RUN_REDIS_TESTS = "true"
./gradlew.bat test --rerun-tasks
Remove-Item Env:RUN_REDIS_TESTS
```

Build file JAR: `./gradlew clean bootJar`. Báo cáo test ở `pharmacy-service/build/reports/tests/test/index.html`.

## Kết quả build và test

Ngày 27/12/2026: `test bootJar wrapper` chạy thành công với JDK 21. Cả 3 test đều pass, không test nào bị skip: 1 test serialization và 2 test tích hợp Redis thật + H2. Test tích hợp đếm SQL trực tiếp qua Hibernate statistics; không dùng mock thay Redis hoặc database.

## Kết quả kiểm tra HTTP trong môi trường soạn bài

Đã gọi HTTP với Redis 7.4.7 thật và H2 thay PostgreSQL để kiểm tra luồng cache:

| Phép đo | Kết quả |
| --- | --- |
| Gọi lần 1 | 464,93 ms; phát sinh 1 SELECT |
| Gọi lần 2 | 12,79 ms; không có SELECT mới |
| 10 lần tiếp theo | 2,50–6,93 ms mỗi lần |
| Key `medicines::1` | Có trong Redis |

Lần 2 chưa đạt dưới 10 ms trong phép đo khởi động nguội, dù đã cache hit. Để đo riêng ảnh hưởng của cache khi ứng dụng đã sẵn sàng, gọi thuốc số 2 vài lần (phép thử dùng 10 lần), sau đó xóa `medicines::1` và gọi thuốc số 1 hai lần liên tiếp. Kết quả đo lại:

| Phép đo sau warm-up | Kết quả |
| --- | --- |
| Lần 1, id=1 chưa có cache | 6,94 ms; 1 SELECT |
| Lần 2, id=1 đã có cache | 2,35 ms; không có SELECT mới |
| 10 lần tiếp theo | 2,09–5,28 ms mỗi lần |

Đây là số đo tham khảo trên H2 với Redis thật; cần chạy lại Compose với PostgreSQL trên máy nộp bài để chụp log và thời gian thực tế. Môi trường soạn bài không có Docker nên chưa kiểm thử PostgreSQL/Compose.

## 7. Đưa lên GitHub và nộp bài

Bài được đặt trong repository `chi-kiri/Moudule_04`, nhánh `main`, thư mục `Session11/Exercise01`. Link nộp bài: https://github.com/chi-kiri/Moudule_04/tree/main/Session11/Exercise01

Dừng database và Redis sau khi học: `docker compose down` tại thư mục chứa Compose. Dữ liệu PostgreSQL được giữ trong volume; Redis cache có thể mất khi container bị tạo lại.

## Tài liệu

- https://docs.spring.io/spring-boot/docs/3.2.12/reference/htmlsingle/#io.caching.provider.redis
- https://docs.spring.io/spring-data/redis/reference/redis/redis-cache.html
