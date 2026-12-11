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
| MySQL | **MySQL Server 8.0.46** cài trực tiếp trên Windows (`C:\Program Files\MySQL\MySQL Server 8.0`), nghe ở `localhost:3306`. Tạo database `petclinic` và user `petclinic`/`petclinic` bằng tài khoản root; không dùng Docker |
| Docker / Docker Compose | không có trên máy này; vì vậy không dùng `scripts/reset-db.sh` |

## Cách dùng MySQL thay Docker
Quy ước nhóm là chạy hộp đen và Selenium trên MySQL (profile `mysql`). Máy này dùng MySQL cài sẵn thay cho container:

- Hộp trắng (JUnit, Mockito) không bị ảnh hưởng: chạy trên H2 / đối tượng giả như quy ước.
- Hộp đen và Selenium **chạy trên ứng dụng dùng MySQL 8.0.46** (`./mvnw spring-boot:run -Dspring-boot.run.profiles=mysql`, `localhost:8080`). Profile dùng sẵn `jdbc:mysql://localhost/petclinic`, user `petclinic`, mật khẩu `petclinic`. Lần khởi động đầu tiên, ứng dụng tự tạo schema và nạp `data.sql` (10 chủ nuôi, 6 bác sĩ, 4 lịch khám).
- Lần chạy trước đó trên H2 (cùng bộ test, cùng kết quả) chỉ còn là lịch sử; số liệu chính thức là số liệu MySQL.
- Dữ liệu mẫu MySQL: lịch khám của thú 7 có ngày 2010-03-04 và 2008-09-04 (H2: 2013-01-01 và 2013-01-04), nên test không so sánh ngày của dữ liệu mẫu.
- Test cần SQL trực tiếp (đối chiếu bảng `visits`, thêm bác sĩ cho BB-08-17) chạy bằng `mysql.exe` với user `petclinic`.
- Không có bước reset DB: mỗi test tạo chủ nuôi và thú mới (tiền tố `Trg...`) nên không phụ thuộc dữ liệu cũ. Các dòng do test tạo vẫn còn trong database `petclinic` của máy này (ví dụ 1 lịch khám có ngày NULL do BB-07-05).

## Cách chạy ứng dụng (đã dùng)
1. Tạo DB một lần: `CREATE DATABASE petclinic; CREATE USER 'petclinic'@'%' IDENTIFIED BY 'petclinic'; GRANT ALL PRIVILEGES ON petclinic.* TO 'petclinic'@'%';`
2. `./mvnw spring-boot:run -Dspring-boot.run.profiles=mysql`, đợi `http://localhost:8080` (log có `The following 1 profile is active: "mysql"`).
3. Chạy test như trong `README.md`.

Khi có Docker, quy trình của nhóm là `scripts/reset-db.sh`, rồi chạy ứng dụng như bước 2.

## Kiểm tra ban đầu
- `./mvnw -q -DskipTests package`: lần đầu báo lỗi định dạng ở 3 file test mới chưa format; sau `./mvnw spring-javaformat:apply` thì thành công.
- `GET /` = 200; `/vets.html` có 2 trang (5 + 1 bác sĩ); `/vets` trả JSON 6 bác sĩ.
- `/actuator/caches` có cache `vets` (Caffeine `UnboundedLocalCache`, không có thời hạn hết hạn).
