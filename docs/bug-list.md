# Danh sách lỗi của nhóm (mẫu và bảng tổng)

Mã lỗi tạm theo người phát hiện (`BUG-K..` Khánh Bùi, `BUG-T..` Trung); nhóm đánh số lại `BUG-001`.. khi chốt. Chi tiết từng lỗi nằm ở `docs/<tên>/06-bugs.md`. Chỉ ghi lỗi đã tái hiện được.
Mức độ: **Cao** (lỗi máy chủ, mất hoặc hỏng dữ liệu, không dùng được chức năng), **Trung bình** (kết quả sai nhưng còn dùng được), **Thấp** (giao diện, thông báo, hành vi chưa chốt).

## Bảng tổng

| ID | Tiêu đề | UC | Test liên quan | Mức độ | Trạng thái | Người phát hiện |
|---|---|---|---|---|---|---|
| BUG-K01 | Chuyển trang làm mất điều kiện tìm | UC01 | BB-01-16, AT-01-04 | Trung bình | Đã tái hiện | Khánh Bùi |
| BUG-K02 | ID chủ nuôi không tồn tại trả 500 thay vì 404 | UC02 (và UC04) | BB-02-05, BB-02-06 | Cao | Đã tái hiện | Khánh Bùi |
| BUG-T01 | Lịch khám để trống ngày vẫn được lưu | UC07 | BB-07-05, WB-processNewVisitForm-P1_nullDate | Trung bình | Đã tái hiện (H2 và MySQL) | Trung |
| BUG-T02 | ID chủ nuôi hoặc thú không tồn tại ở form lịch khám trả 500 thay vì 404 (cùng nguyên nhân BUG-K02) | UC07 | BB-07-13..16 | Cao | Đã tái hiện (H2 và MySQL) | Trung |
| BUG-T03 | Danh sách bác sĩ bị cache, bác sĩ thêm sau không hiện (phụ thuộc quyết định D5 của SRS) | UC08 | BB-08-17, `VetCacheKnownBugTests` | Thấp đến trung bình | Đã tái hiện trên MySQL (BB-08-17) và ở mức tích hợp (H2) | Trung |

Các điểm nghi trong kế hoạch của Khánh Vũ và Nam Anh (trùng chủ nuôi, tên thú khác dấu trên MySQL, sửa thú với loại trống) chưa có trong bảng vì chưa có số liệu của họ.

## Mẫu chi tiết một lỗi (chép cho mỗi lỗi)

```
## BUG-xxx: <tiêu đề ngắn, nêu hiện tượng>

| Mục | Nội dung |
|---|---|
| Test liên quan | <mã test> (yêu cầu FR-..-..) |
| Mức độ | <Cao | Trung bình | Thấp> (lý do) |
| Các bước tái hiện | 1. ... 2. ... 3. ... (kèm lệnh curl nếu có) |
| Kết quả mong đợi | <theo SRS> |
| Kết quả thực tế | <mã trạng thái, thông báo, số liệu> |
| Gợi ý nguyên nhân | <file, hàm, dòng> |
| Ảnh chụp | `screenshots/<tên>.png` |
```

## Ví dụ đã điền (trích từ `docs/khanhbui/06-bugs.md`, không sửa file gốc)

### BUG-K01: Chuyển trang làm mất điều kiện tìm

| Mục | Nội dung |
|---|---|
| Test liên quan | BB-01-16, AT-01-04 (yêu cầu FR-01-06) |
| Mức độ | Trung bình |
| Các bước tái hiện | 1. Có từ 6 chủ nuôi cùng tiền tố họ. 2. Mở `/owners/find`, tìm tiền tố đó. 3. Bấm liên kết trang `2`. |
| Kết quả mong đợi | Trang 2 chỉ chứa chủ nuôi có họ bắt đầu bằng tiền tố đã tìm. |
| Kết quả thực tế | Liên kết trang là `/owners?page=2`, mất `lastName`; trang 2 hiện 5 chủ nuôi bất kỳ. |
| Gợi ý nguyên nhân | `templates/owners/ownersList.html`: liên kết phân trang không kèm `lastName`. |
| Ảnh chụp | `khanhbui/screenshots/BB_01_16.png`, `AT_01_04.png` |

### BUG-K02: ID chủ nuôi không tồn tại trả 500 thay vì 404

| Mục | Nội dung |
|---|---|
| Test liên quan | BB-02-05, BB-02-06 (yêu cầu FR-02-05) |
| Mức độ | Cao |
| Các bước tái hiện | Mở `/owners/9999` hoặc `/owners/0`. |
| Kết quả mong đợi | Trang lỗi rõ ràng, mã 404. |
| Kết quả thực tế | Mã 500; phản hồi JSON còn chứa stack trace. |
| Gợi ý nguyên nhân | `OwnerController.showOwner` / `findOwner` ném `IllegalArgumentException`, không ánh xạ sang 404. |
| Ảnh chụp | `khanhbui/screenshots/BB_02_05.png`, `BB_02_06.png` |
