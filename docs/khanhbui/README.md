# Phần việc của Khánh Bùi – UC01 (Tìm chủ nuôi), UC02 (Xem chi tiết chủ nuôi)

## Thứ tự chạy
1. Đặt lại DB: `scripts/reset-db.sh` (cần Docker; chạy trong Git Bash).
2. Chạy ứng dụng với MySQL: `./mvnw spring-boot:run -Dspring-boot.run.profiles=mysql` (đợi `http://localhost:8080` lên).
3. Chạy test (ở terminal khác).

Sau mỗi lần reset DB phải khởi động lại ứng dụng, vì `data.sql` chỉ nạp khi ứng dụng khởi động.

## Lệnh chạy từng bộ test
| Bộ test | Lệnh | Cần ứng dụng chạy? |
|---|---|---|
| Hộp trắng (JUnit 5, Mockito) | `./mvnw test -Dtest='*WhiteBoxTests'` | Không |
| Hộp đen | `cd selenium-tests && ../mvnw -f pom.xml test -Dtest=Uc01Uc02BlackBoxTests` | Có |
| Selenium | `cd selenium-tests && ../mvnw -f pom.xml test -Dtest=OwnerSearchSeleniumTests` | Có |
| Độ phủ JaCoCo | `./mvnw verify -Dtest='OwnerControllerWhiteBoxTests,OwnerGetPetWhiteBoxTests'` | Không |

Tùy chọn Selenium: `-Dheadless=false` (xem trình duyệt), `-DbaseUrl=http://...` (đổi địa chỉ ứng dụng).

## Tổng hợp kết quả
| Nhóm | Tổng | Đạt | Không đạt |
|---|---|---|---|
| Hộp trắng | 15 | 15 | 0 |
| Hộp đen | 24 | 21 | 3 (BB-01-16, BB-02-05, BB-02-06) |
| Selenium | 6 | 5 | 1 (AT-01-04) |
| **Cộng** | **45** | **41** | **4** (quy về 2 lỗi: BUG-K01, BUG-K02) |

## Các file kết quả
- `00-environment.md`: phiên bản và môi trường.
- `04-whitebox-results.md`: kết quả hộp trắng.
- `05-blackbox-results.md`: kết quả hộp đen.
- `05-selenium-results.md`: kết quả Selenium.
- `06-coverage.md`: độ phủ JaCoCo.
- `06-bugs.md`: danh sách lỗi.
- `screenshots/`: ảnh chụp các test lỗi (tên theo ID test).

## Mã nguồn test
- `src/test/java/.../owner/OwnerControllerWhiteBoxTests.java`, `OwnerGetPetWhiteBoxTests.java`
- `selenium-tests/` (project Maven riêng, package `...selenium.khanhbui`)
