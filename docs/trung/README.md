# Phần việc của Trung: UC07 (Thêm lịch khám), UC08 (Xem danh sách bác sĩ)

Nhánh `trung/uc07-uc08`. **Lưu ý môi trường:** máy chạy các test này không có Docker và MySQL (xem `00-environment.md`), nên hộp đen và Selenium chạy trên H2. Phải chạy lại trên MySQL trước khi nộp.

## Thứ tự chạy
1. Hộp trắng không cần ứng dụng.
2. Với hộp đen và Selenium, đặt lại DB và chạy ứng dụng:
   - Có Docker: `scripts/reset-db.sh` rồi `./mvnw spring-boot:run -Dspring-boot.run.profiles=mysql` (đợi `http://localhost:8080`). Sau mỗi lần reset DB phải khởi động lại ứng dụng vì `data.sql` chỉ nạp lúc khởi động.
   - Không có Docker (đã dùng cho kết quả hiện tại): `./mvnw spring-boot:run` (H2, dữ liệu sạch mỗi lần khởi động).
3. Chạy test ở terminal khác.

## Lệnh chạy từng bộ test
| Bộ test | Lệnh | Cần ứng dụng chạy? |
|---|---|---|
| Hộp trắng (JUnit 5, Mockito) | `./mvnw test -Dtest='VisitControllerWhiteBoxTests,VetControllerWhiteBoxTests,PetTypeFormatterWhiteBoxTests'` | Không |
| Hộp đen | `cd selenium-tests && ../mvnw -f pom.xml test -Dtest=Uc07Uc08BlackBoxTests` | Có |
| Selenium | `cd selenium-tests && ../mvnw -f pom.xml test -Dtest=VisitVetSeleniumTests` | Có |
| Tái hiện lỗi cache (BUG-T03) | `./mvnw test -DrunKnownBugs=true -Dtest=VetCacheKnownBugTests` | Không (H2 trong test) |
| Độ phủ JaCoCo | `./mvnw verify -Dmaven.test.failure.ignore=true -Dtest='VisitControllerWhiteBoxTests,VetControllerWhiteBoxTests,PetTypeFormatterWhiteBoxTests'` | Không |

Tùy chọn Selenium: `-Dheadless=false` (xem trình duyệt), `-DbaseUrl=http://...` (đổi địa chỉ). Định dạng mã: `./mvnw spring-javaformat:apply` trước khi commit.
`./mvnw test` đang đỏ vì `WB_processNewVisitForm_P1_nullDate` (BUG-T01, lỗi thật) cho đến khi lỗi được sửa.

## Tổng hợp kết quả
| Nhóm | Tổng | Đạt | Không đạt |
|---|---|---|---|
| Hộp trắng | 28 | 27 | 1 (WB-processNewVisitForm-P1_nullDate) |
| Hộp đen (H2, tạm) | 37 (+1 thủ công chưa chạy) | 32 | 5 (BB-07-05, BB-07-13, BB-07-14, BB-07-15, BB-07-16) |
| Selenium (H2, tạm) | 6 | 6 | 0 |
| **Cộng** | **71** | **65** | **6** (quy về 2 lỗi: BUG-T01, BUG-T02) |

Thêm BUG-T03 (cache bác sĩ) tái hiện bằng `VetCacheKnownBugTests`, không tính vào bảng trên.

## Checklist
- [x] SRS UC07, UC08 (tiếng Anh) với activity, sequence, use case phân rã (Mermaid); chưa xuất PNG
- [x] Hộp đen ≥ 18 test case (37 tự động + 1 thủ công)
- [x] Hộp trắng 4 hàm, V(G) = 3, 3, 2, 3
- [x] Selenium 6 kịch bản
- [x] Danh sách lỗi mẫu cho nhóm (`../bug-list.md`), tổng hợp (`../results-summary.md`), dàn ý slide (`../slides-outline.md`)
- [x] Bản nháp các mục báo cáo (`report/`)
- [ ] Chạy lại hộp đen, Selenium và BB-08-17 trên MySQL
- [ ] Nhóm chốt quyết định D1..D8 trong SRS (nhất là D2, D5) và mã yêu cầu
- [ ] Xuất sơ đồ Mermaid ra PNG (`npx @mermaid-js/mermaid-cli`; chưa chạy)
- [ ] Chuyển Selenium sang khung chung của Nam Anh khi có trên `main`
- [ ] Review chéo (Nam Anh duyệt bài của Trung), push, PR

## Các file
- `00-environment.md`: phiên bản và môi trường (kèm giới hạn).
- `01-srs-uc07-uc08.md`: SRS (tiếng Anh) và danh sách quyết định cần nhóm chốt.
- `04-whitebox-results.md`: thiết kế (CFG, V(G), đường cơ sở) và kết quả hộp trắng.
- `05-blackbox-results.md`: thiết kế, kết quả hộp đen, lệnh curl, ma trận yêu cầu.
- `05-selenium-results.md`: kết quả Selenium.
- `06-coverage.md`: độ phủ JaCoCo.
- `06-bugs.md`: danh sách lỗi.
- `screenshots/`: ảnh minh chứng (tên theo ID test; `BUG-T01-owner-page-blank-date.png` chụp tay bằng Chrome headless).
- `report/`: bản nháp các mục báo cáo 2.1.4, 2.3.9 đến 2.3.11, 2.4.4, 2.5.4, 2.6.4, 2.7.2, 2.7.4.

## Mã nguồn test
- `src/test/java/.../owner/VisitControllerWhiteBoxTests.java`, `owner/PetTypeFormatterWhiteBoxTests.java`, `vet/VetControllerWhiteBoxTests.java`, `vet/VetCacheKnownBugTests.java`
- `selenium-tests/` package `...selenium.trung`
