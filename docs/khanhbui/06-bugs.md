# Danh sách lỗi tìm được (Khánh Bùi)

Số tạm `BUG-K01`, `BUG-K02` để nhóm đổi sau. Cả hai đã tái hiện bằng test tự động và bằng curl trên MySQL.

## BUG-K01: Chuyển trang làm mất điều kiện tìm

| Mục | Nội dung |
|---|---|
| Test liên quan | BB-01-16, AT-01-04 (yêu cầu FR-01-06) |
| Mức độ | Trung bình |
| Các bước tái hiện | 1. Có từ 6 chủ nuôi cùng tiền tố họ (ví dụ `Bnk`). 2. Mở `/owners/find`, tìm tiền tố đó. 3. Bấm liên kết trang `2`. |
| Kết quả mong đợi | Trang 2 chỉ chứa các chủ nuôi có họ bắt đầu bằng tiền tố đã tìm (test dùng 6 chủ nuôi, mong đợi 1 dòng). |
| Kết quả thực tế | Liên kết trang là `/owners?page=2`, mất `lastName`. Trang 2 hiện 5 chủ nuôi bất kỳ (test báo "expected 1 but was 5"). Bằng curl: `/owners?page=2` có 0 dòng chứa `Bnk`, còn `/owners?lastName=Bnk&page=2` có 5 dòng. |
| Gợi ý nguyên nhân | `src/main/resources/templates/owners/ownersList.html`: các liên kết phân trang chỉ ghép `'/owners?page=' + ...`, không kèm `lastName`. |
| Ảnh chụp | `screenshots/BB_01_16.png`, `screenshots/AT_01_04.png` |

## BUG-K02: ID chủ nuôi không tồn tại trả 500 thay vì 404

| Mục | Nội dung |
|---|---|
| Test liên quan | BB-02-05 (`/owners/9999`), BB-02-06 (`/owners/0`) (yêu cầu FR-02-05) |
| Mức độ | Cao (lỗi máy chủ cho dữ liệu nhập sai; trả cả stack trace) |
| Các bước tái hiện | Mở `/owners/9999` hoặc `/owners/0`. |
| Kết quả mong đợi | Trang lỗi rõ ràng với mã 404. |
| Kết quả thực tế | Mã 500. Khi gọi bằng curl, phản hồi JSON còn chứa cả stack trace (`IllegalArgumentException: Owner not found with id: 9999 ...`). |
| Gợi ý nguyên nhân | `OwnerController.showOwner` (và `findOwner`) ném `IllegalArgumentException` khi không có chủ nuôi, không được ánh xạ sang 404. |
| Đối chiếu cho Khánh Vũ | `/owners/9999/edit` cũng trả **500** (kiểm bằng curl), cùng nguyên nhân vì dùng chung `findOwner`. |
| Ảnh chụp | `screenshots/BB_02_05.png`, `screenshots/BB_02_06.png` |

Các điểm đã kiểm tra và không phải lỗi: `page=abc` và `/owners/abc` trả 400; `page=0`, `-1`, `999` chuyển về trang 1.
