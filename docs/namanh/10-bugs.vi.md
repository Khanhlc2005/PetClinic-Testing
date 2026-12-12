# Danh sách lỗi tạm UC05–UC06

**Người ghi nhận:** Nam Anh  
**Nguồn:** 9 ca không đạt trong [27 ca hộp đen](09-blackbox-results.vi.md), chạy trên MySQL mẫu sạch ngày 10/12/2026.  
**Quy ước:** `BUG-NA*` là mã nội bộ tạm; Trung đổi sang mã chung khi ghép danh sách lỗi nhóm.

| Mã tạm | Ca liên quan | Mô tả và tác động | Kết quả đúng theo SRS |
| --- | --- | --- | --- |
| BUG-NA01 | BB-05-07 | `Léo` khác `Leo` theo SRS nhưng MySQL coi là trùng và ứng dụng trả 500. Nhân viên không thêm được tên hợp lệ. | Lưu `Léo` thành thú riêng cạnh `Leo`. |
| BUG-NA02 | BB-05-08, BB-05-17 | Không bỏ khoảng trắng đầu/cuối trước khi so sánh và lưu tên. Có thể thêm ` Leo ` cạnh `Leo`; tên `  NamAnhTrim  ` bị lưu sai. | Chuẩn hóa tên, kiểm tra trùng/độ dài trên tên đã chuẩn hóa, lưu tên đã chuẩn hóa. |
| BUG-NA03 | BB-05-16, BB-06-10 | Chủ nuôi `9999` không tồn tại nhưng GET/POST trả 500, không có trang 404 đúng yêu cầu. | Trả HTTP 404 rõ ràng, không tạo hoặc sửa dữ liệu. |
| BUG-NA04 | BB-06-05, BB-06-07 | Khi POST sửa thú bỏ hẳn `birthDate` hoặc `type`, ứng dụng trả 302 thành công và giữ giá trị cũ, không báo trường bắt buộc. | Trở lại form, báo lỗi trường bị thiếu, không xác nhận sửa thành công. |
| BUG-NA05 | BB-06-08, BB-06-09 | Pet ID không tồn tại hoặc thuộc chủ khác làm GET/POST trả 500. | Trả HTTP 404 rõ ràng, không sửa hoặc thêm thú. |

## Bằng chứng và tái hiện

- BUG-NA01: chạy `BB_05_07` trên dữ liệu mẫu có `Leo`; xem [ảnh trang lỗi](screenshots/BB_05_07.png), [log ràng buộc MySQL](blackbox-evidence/BB_05_07_app.log) và [dữ liệu sau ca](blackbox-evidence/BB_05_07_db.tsv).
- BUG-NA02: chạy `BB_05_08` hoặc `BB_05_17`; xem [ảnh hai Leo](screenshots/BB_05_08.png) và [tên được lưu nguyên khoảng trắng](blackbox-evidence/BB_05_17_db.tsv).
- BUG-NA03: chạy `BB_05_16` hoặc `BB_06_10`; xem [GET](blackbox-evidence/BB_05_16_GET.txt) và [POST](blackbox-evidence/BB_05_16_POST.txt) đều ghi mã 500.
- BUG-NA04: chạy `BB_06_05` hoặc `BB_06_07`; xem [POST thiếu ngày](blackbox-evidence/BB_06_05_POST.txt) và [POST thiếu loại](blackbox-evidence/BB_06_07_POST.txt) đều ghi mã 302, còn [MySQL](blackbox-evidence/BB_06_05_db.tsv) giữ dữ liệu cũ.
- BUG-NA05: chạy `BB_06_08` hoặc `BB_06_09`; xem [GET pet không tồn tại](blackbox-evidence/BB_06_08_GET.txt) và [POST pet sai chủ](blackbox-evidence/BB_06_09_POST.txt) đều ghi mã 500.

Để tái hiện một ca, dừng web đang dùng cổng `8081`, rồi từ thư mục gốc chạy `SKIP_BUILD=true ./scripts/run-namanh-blackbox.sh BB_05_07` (thay mã ca). Script tự reset MySQL riêng của PetClinic trên `3307`, khởi động lại web và cập nhật log trong `docs/namanh/blackbox-runs/nhat-ky-27-ca.tar.gz`.
