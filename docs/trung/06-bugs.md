# Danh sách lỗi tìm được (Trung)

Số tạm `BUG-T01`..`BUG-T03` để nhóm đánh số lại sau. Môi trường tái hiện: ứng dụng H2 (xem `00-environment.md`); cần xác nhận lại trên MySQL. Mẫu chung của nhóm: `../bug-list.md`.

## BUG-T01: Lịch khám để trống ngày vẫn được lưu

| Mục | Nội dung |
|---|---|
| Test liên quan | BB-07-05, WB-processNewVisitForm-P1_nullDate (yêu cầu FR-07-02) |
| Mức độ | Trung bình (dữ liệu sai được lưu và hiện ra ô ngày trống; không có lỗi cho người dùng) |
| Các bước tái hiện | 1. Mở form lịch khám của một thú. 2. Xóa ngày (hoặc gửi trực tiếp `date=`). 3. Nhập mô tả, gửi. Bằng curl: `curl -i -d "date=&description=no date given" http://localhost:8080/owners/11/pets/14/visits/new` (đổi id cho phù hợp). Ghi chú: ô ngày của Chrome cho xóa ngày, form không có thuộc tính `required`. |
| Kết quả mong đợi | Form hiện lại với lỗi ở ô ngày; không lưu gì (FR-07-02). |
| Kết quả thực tế | 302 về trang chủ nuôi, thông báo thành công; lịch khám được lưu, dòng của thú hiện **ngày trống** với mô tả "no date given". Test báo: `Status expected:<200> but was:<302>`. |
| Gợi ý nguyên nhân | `VisitController.processNewVisitForm` chỉ từ chối khi `date != null && !date.isAfter(today)`; `Visit.date` không có `@NotNull`; cột `visits.visit_date` cho phép NULL (`schema.sql`). |
| Ảnh chụp | `screenshots/BB_07_05.png` (phản hồi 302), `screenshots/BUG-T01-owner-page-blank-date.png` (trang chủ nuôi với lịch khám ngày trống) |
| Chưa làm được | Đối chiếu `SELECT * FROM visits WHERE visit_date IS NULL` trên MySQL (không có MySQL). |

## BUG-T02: ID chủ nuôi hoặc thú không tồn tại ở form lịch khám trả 500 thay vì 404

| Mục | Nội dung |
|---|---|
| Test liên quan | BB-07-13 (`GET /owners/9999/pets/1/visits/new`), BB-07-14 (thú `99999`), BB-07-15 (thú của chủ nuôi khác), BB-07-16 (`POST` cho chủ nuôi 9999) (yêu cầu FR-07-09) |
| Mức độ | Cao (lỗi máy chủ cho dữ liệu nhập sai; phản hồi JSON chứa cả stack trace) |
| Các bước tái hiện | `curl -i http://localhost:8080/owners/9999/pets/1/visits/new`; `curl -i http://localhost:8080/owners/1/pets/7/visits/new`; `curl -i -d "date=2026-12-20&description=test" http://localhost:8080/owners/9999/pets/1/visits/new`. Trên trình duyệt: mở các địa chỉ đầu, thấy trang lỗi "An internal server error occurred." |
| Kết quả mong đợi | 404 với trang lỗi chuẩn, không lưu gì. |
| Kết quả thực tế | 500 cho cả 4 trường hợp. Phản hồi JSON (khi không gửi `Accept: text/html`) có `trace: java.lang.IllegalArgumentException: Owner not found with id: 9999 ...`. |
| Gợi ý nguyên nhân | `VisitController.loadPetWithVisit` ném `IllegalArgumentException` khi không có chủ nuôi hoặc thú, không được ánh xạ sang 404. Cùng nguyên nhân với BUG-K02 (UC02). Nên sửa chung ở một chỗ (ví dụ một `@ExceptionHandler`/`ResponseStatusException` dùng chung). |
| Ảnh chụp | `screenshots/BB_07_13.png`, `BB_07_14.png`, `BB_07_15.png`, `BB_07_16.png` |

## BUG-T03: Danh sách bác sĩ bị cache, bác sĩ thêm sau không hiện

| Mục | Nội dung |
|---|---|
| Test liên quan | `VetCacheKnownBugTests.KB_vetCache_newVetIsVisible` (tích hợp, H2), BB-08-17 (thủ công trên MySQL, chưa chạy) (yêu cầu FR-08-07) |
| Mức độ | Thấp đến trung bình. **Phụ thuộc quyết định D5 của SRS**: nếu nhóm chấp nhận dữ liệu cũ thì đây là hành vi thiết kế, không phải lỗi. |
| Các bước tái hiện | `./mvnw test -DrunKnownBugs=true -Dtest=VetCacheKnownBugTests`. Test gọi `VetRepository.findAll()` (nạp cache), thêm bác sĩ bằng SQL (`INSERT INTO vets ... 'CacheProbe'`), gọi lại `findAll()`, rồi xóa bác sĩ thử. Thủ công trên MySQL: xem quy trình BB-08-17 trong `05-blackbox-results.md`. |
| Kết quả mong đợi | Lần gọi thứ hai thấy 7 bác sĩ. |
| Kết quả thực tế | `Expected size: 7 but was: 6`: bác sĩ mới không hiện. Cả `/vets.html` và `/vets` dùng `@Cacheable("vets")`; `/actuator/caches` cho thấy cache `vets` là Caffeine `UnboundedLocalCache`, không có thời hạn hết hạn nên dữ liệu cũ tồn tại đến khi khởi động lại. |
| Gợi ý nguyên nhân | `VetRepository.findAll()` và `findAll(Pageable)` có `@Cacheable("vets")`; `CacheConfiguration` không đặt thời hạn hay cơ chế xóa cache. |
| Ảnh chụp | Không có (tái hiện ở mức tích hợp, không qua giao diện). Cần chụp `/vets.html` trước và sau khi chèn bác sĩ khi chạy được trên MySQL. |
| Giới hạn | Chưa kiểm chứng trên MySQL qua giao diện; cấu hình cache giống nhau giữa H2 và MySQL nên kết quả tích hợp được coi là bằng chứng ban đầu, không phải bằng chứng cuối. |

## Các điểm đã kiểm tra và không phải lỗi
- Trình duyệt chặn ngày nhỏ hơn `min` (Chrome `rangeUnderflow`); khi bỏ `min` thì server tự từ chối ngày quá khứ và hôm nay với "Visit date must be in the future" (AT-07-03, BB-07-01, BB-07-02).
- `page=abc` và số quá lớn ở `/vets.html` trả 400; `page=0`, `-1`, `3` chuyển về trang 1; `page=` rỗng dùng trang 1.
- `/vets` hỗ trợ cả JSON và XML (`Accept: application/xml` trả 200).
- Mô tả chứa `<script>` được escape khi hiển thị; tham số thừa `id` không ghi đè lịch khám có sẵn.
- Lịch khám cùng ngày cho cùng một thú: được phép (quyết định D3 của SRS), không ghi lỗi.
