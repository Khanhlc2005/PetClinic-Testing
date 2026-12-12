# Kết quả kiểm thử Selenium UC07, UC08 (Trung)

- Người chạy: Trung. Lớp test: `VisitVetSeleniumTests` (Selenium 4.54.0, Chrome 158 headless; Page Object: `VisitFormPage`, `VetListPage`, `OwnerDetailsPage`, `OwnerFormPage`, `PetFormPage`).
- **Môi trường: ứng dụng chạy profile `mysql` trên MySQL Server 8.0.46 ở `localhost:8080`** (xem `00-environment.md`). Trước đó đã chạy trên H2 và cho cùng kết quả (6/6 đạt).
- Lệnh: `cd selenium-tests && ../mvnw -f pom.xml test -Dtest=VisitVetSeleniumTests` (thêm `-Dheadless=false` để xem trình duyệt, `-DbaseUrl=...` để đổi địa chỉ).
- Chỉ dùng explicit wait (`WebDriverWait`), không dùng `Thread.sleep`. Thông báo thành công tự ẩn sau 3 giây nên được đọc ngay sau khi chuyển trang.
- Khung dùng riêng (`TrungBaseTest`, theo mẫu của Khánh); khi khung chung của Nam Anh có trên `main` thì chuyển sang (lúc kiểm tra chưa có).
- Kết quả: **6 kịch bản, 6 đạt, 0 không đạt**.

| ID | Kịch bản | Kết quả mong đợi | Kết quả thực tế | Trạng thái | Mã lỗi |
|---|---|---|---|---|---|
| AT-07-01 | Mở form lịch khám của thú mới; đặt ngày D+3, nhập mô tả; gửi | Về trang chủ nuôi, thông báo "Your visit has been booked" hiện ngay, dòng của thú có ngày và mô tả | Đúng | Đạt | |
| AT-07-02 | Đặt ngày hợp lệ, để trống mô tả; gửi | Ở lại form, lỗi dưới ô mô tả; chủ nuôi không có lịch khám mới | Đúng | Đạt | |
| AT-07-03 | Đặt ngày hôm qua; gửi. Sau đó bỏ thuộc tính `min` bằng JavaScript và gửi lại | Bước 1: trình duyệt chặn (`rangeUnderflow` đúng, trang không tải lại, không có lỗi từ server). Bước 2: server từ chối, lỗi "Visit date must be in the future", không lưu | Đúng cả hai bước: Chrome chặn ngày nhỏ hơn `min`; khi bỏ `min`, server tự từ chối | Đạt | |
| AT-08-01 | Mở `/vets.html` | 5 dòng: James Carter \| none, Helen Leary \| radiology, Linda Douglas \| dentistry surgery, Rafael Ortega \| surgery, Henry Stevens \| radiology; có "next", không có "previous" | Đúng | Đạt | |
| AT-08-02 | Bấm trang 2, rồi "first" | Trang 2: 1 dòng Sharon Jenkins \| none, có "previous", không có "next"; sau "first": URL `?page=1`, 5 dòng | Đúng | Đạt | |
| AT-07-04 | Luồng đầy đủ bằng giao diện: thêm chủ nuôi, thêm thú (dog), mở form lịch khám (ngày mặc định = ngày mai), đặt ngày D+7, mô tả; gửi | Thông báo thành công; dòng của thú có ngày và mô tả | Đúng | Đạt | |

Ghi chú về AT-07-03: yêu cầu của kế hoạch nhóm là thử cả giao diện lẫn gửi trực tiếp. Phía giao diện ở đây (trình duyệt chặn) và phía server (gửi qua Postman hoặc `HttpClient`) được tách ra: bước 2 của AT-07-03 và BB-07-01, BB-07-02, BB-07-05..07 kiểm tra server.
