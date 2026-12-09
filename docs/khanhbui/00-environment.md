# Môi trường kiểm thử (Khánh Bùi – UC01, UC02)

| Thành phần | Phiên bản |
|---|---|
| Hệ điều hành | Windows 11 (chạy lệnh qua Git Bash) |
| JDK | OpenJDK 27.0.1 (dự án nhắm tới Java 17) |
| Maven | Maven Wrapper `./mvnw`, Apache Maven 3.10.2 |
| Spring PetClinic | commit `1a87d29` (4.0.0-SNAPSHOT) |
| Git | 2.46.0 |
| Docker / Compose | 29.10.1 / v5.8.1 |
| MySQL | image `mysql:26.10` (MySQL Community Server 26.10.0), xem `docker-compose.yml` |
| Chrome | 158.0.8127.108 (Selenium Manager tự tải driver) |

## Cách chạy ứng dụng với MySQL
1. `scripts/reset-db.sh` (đặt lại dữ liệu mẫu).
2. `./mvnw spring-boot:run -Dspring-boot.run.profiles=mysql`
3. Mở `http://localhost:8080`.

`data.sql` chỉ nạp khi ứng dụng khởi động, nên sau khi reset DB phải khởi động lại ứng dụng.

## Kết quả kiểm tra ban đầu
- `./mvnw -q -DskipTests package`: thành công.
- `GET /` trả 200 với profile `mysql`.
- `/owners` có 10 chủ nuôi, 2 trang, mỗi trang 5 (id 1–5 và 6–10).
