# Kết quả kiểm thử Selenium UC01 (Khánh Bùi)

- Người chạy: Khánh Bùi. Lớp test: `OwnerSearchSeleniumTests` (Selenium 4.54.0, Chrome 158 headless, Page Object: `FindOwnersPage`, `OwnersListPage`, `OwnerDetailsPage`).
- Ứng dụng chạy profile `mysql` ở `localhost:8080`; DB đặt lại bằng `scripts/reset-db.sh`.
- Lệnh: `cd selenium-tests && ../mvnw -f pom.xml test` (thêm `-Dheadless=false` để xem trình duyệt, `-DbaseUrl=...` để đổi địa chỉ).
- Chỉ dùng explicit wait (`WebDriverWait`), không dùng `Thread.sleep`.
- Kết quả: **6 kịch bản, 5 đạt, 1 không đạt** (AT-01-04).

| ID | Kịch bản | Kết quả mong đợi | Kết quả thực tế | Trạng thái | Mã lỗi |
|---|---|---|---|---|---|
| AT-01-01 | Tìm `Zzzz` | Thông báo "has not been found" | Đúng | Đạt | |
| AT-01-02 | Tìm `Franklin` | Chuyển đến chi tiết George Franklin | Đúng | Đạt | |
| AT-01-03 | Tìm `Davis` | Danh sách Betty Davis và Harold Davis | Đúng | Đạt | |
| AT-01-04 | Tạo 6 chủ nuôi cùng tiền tố, tìm, kiểm tra trang 1 có 5 dòng, bấm trang 2 | Trang 2 có đúng 1 dòng của tiền tố | Trang 1 đúng (5 dòng). Trang 2 có **5 dòng**, không lọc theo tiền tố | **Không đạt** | BUG-K01 |
| AT-01-05 | Từ danh sách Davis bấm "Harold Davis" | Mở `/owners/4`, tên Harold Davis | Đúng | Đạt | |
| AT-01-06 | Để trống ô tìm, bấm Find Owner | Danh sách trang 1 có 5 dòng | Đúng | Đạt | |

Ảnh chụp test lỗi: `screenshots/AT_01_04.png`.
