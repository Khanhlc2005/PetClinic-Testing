# Môi trường kiểm thử (Trung – UC07, UC08)

| Thành phần | Phiên bản |
|---|---|
| Hệ điều hành | Windows 11 Pro 10.0.26300 (lệnh chạy qua Git Bash) |
| JDK | Temurin OpenJDK 17.0.20.1 |
| Maven | Maven Wrapper `./mvnw`, Apache Maven 3.10.2 |
| Spring PetClinic | 4.0.0-SNAPSHOT (Spring Boot 4.2.0), mã nguồn commit `1a87d29` |
| Git | 2.56.0 |
| Chrome | 158.0.8127.108 (Selenium Manager tự tải driver) |
| Selenium / JUnit / AssertJ | 4.54.0 / 5.14.5 / 3.27.7 (`selenium-tests/pom.xml`) |
| Mockito / JaCoCo | 5.24.0 / 0.8.16 |
| Docker / Docker Compose | **không có trên máy này** (`docker: command not found`) |
| MySQL | **không có** (không có Docker, không có dịch vụ MySQL; WSL hỏng: `Wsl/Service/CreateInstance/MountDisk/ERROR_PATH_NOT_FOUND`) |

## Ảnh hưởng và cách xử lý
Quy ước nhóm là chạy hộp đen và Selenium trên MySQL (`scripts/reset-db.sh`, profile `mysql`). Máy này không chạy được MySQL, nên:

- Hộp trắng (JUnit, Mockito) không bị ảnh hưởng: chạy trên H2 / đối tượng giả như quy ước.
- Hộp đen và Selenium **đã chạy trên ứng dụng dùng H2** (`./mvnw spring-boot:run`, profile mặc định, `localhost:8080`). Đây là kết quả tạm, phải chạy lại trên MySQL trước khi nộp. Khác biệt đã biết giữa dữ liệu mẫu H2 và MySQL: ngày của các lịch khám mẫu (H2: 2013-01-01 và 2013-01-04 cho thú 7; MySQL: 2010-03-04 và 2008-09-04), nên test không so sánh ngày của dữ liệu mẫu.
- Các test cần SQL trực tiếp vào MySQL (đối chiếu bảng `visits`, thêm bác sĩ bằng SQL) **chưa chạy**. Điểm nghi "danh sách bác sĩ bị cache" được tái hiện thay bằng test tích hợp trên H2 (`VetCacheKnownBugTests`), xem `06-bugs.md`.

## Cách chạy ứng dụng (đã dùng)
1. `./mvnw spring-boot:run` (H2, dữ liệu mẫu nạp lúc khởi động; mỗi lần khởi động lại là dữ liệu sạch).
2. Mở `http://localhost:8080`.

Khi có Docker: `scripts/reset-db.sh`, rồi `./mvnw spring-boot:run -Dspring-boot.run.profiles=mysql`, sau đó chạy lại các bộ test như trong `README.md`.

## Kiểm tra ban đầu (H2)
- `./mvnw -q -DskipTests package`: lần đầu báo lỗi định dạng ở 3 file test mới chưa format; sau `./mvnw spring-javaformat:apply` thì thành công.
- `GET /` = 200; `/vets.html` có 2 trang (5 + 1 bác sĩ); `/vets` trả JSON 6 bác sĩ.
- `/actuator/caches` có cache `vets` (Caffeine `UnboundedLocalCache`, không có thời hạn hết hạn).
