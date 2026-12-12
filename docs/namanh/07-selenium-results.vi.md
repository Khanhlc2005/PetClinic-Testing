# Kết quả kiểm thử Selenium UC05–UC06

**Người thực hiện:** Nam Anh  
**Ngày chạy:** 10/12/2026, kết thúc lúc 18:06 (giờ Việt Nam)  
**Trạng thái:** Đạt 6/6 ca trong một lượt chạy trên dữ liệu mẫu sạch.

## Môi trường và điều kiện đầu

- Ứng dụng Spring PetClinic chạy profile `mysql` ở `http://localhost:8081`; log ứng dụng ghi JDBC URL `jdbc:mysql://localhost:3307/petclinic`.
- MySQL của riêng dự án được đặt lại bằng `PETCLINIC_MYSQL_PORT=3307 ./scripts/reset-db.sh`, sau đó ứng dụng được khởi động lại để nạp dữ liệu mẫu.
- Trước khi chạy, truy vấn MySQL xác nhận chủ nuôi 1 chỉ có thú `Leo`; trang `/owners/1` trả HTTP 200.
- Mã test dùng Selenium WebDriver với Chrome, JUnit 5 và Maven Surefire. Lệnh chạy từ thư mục `selenium-tests`:

```bash
../mvnw -f pom.xml test -Dtest=PetSeleniumTests -Dheadless=false -DbaseUrl=http://localhost:8081
```

## Kết quả từng ca

| Mã ca | Nội dung | Kết quả thực tế | Trạng thái | Ảnh minh chứng |
| --- | --- | --- | --- | --- |
| AT-05-01 | Thêm thú hợp lệ | Thông báo thêm thành công; tên, ngày sinh và loại xuất hiện ở trang chủ nuôi. | Đạt | `screenshots/AT_05_01_success.png` |
| AT-05-02 | Thêm tên trùng `Leo` | Biểu mẫu báo lỗi tên; danh sách thú không đổi. | Đạt | `screenshots/AT_05_02_error.png` |
| AT-05-03 | Thiếu ngày sinh | Biểu mẫu báo lỗi ngày sinh; danh sách thú không đổi. | Đạt | `screenshots/AT_05_03_error.png` |
| AT-05-04 | Ngày sinh tương lai | Biểu mẫu báo lỗi ngày sinh; danh sách thú không đổi. | Đạt | `screenshots/AT_05_04_error.png` |
| AT-06-01 | Sửa thú hợp lệ | Tên và loại được cập nhật; mã thú không đổi, tên cũ không còn. | Đạt | `screenshots/AT_06_01_success.png`, `screenshots/AT_06_01_data.png` |
| AT-06-02 | Sửa thú thành tên trùng `Leo` | Biểu mẫu báo lỗi tên; thú thử giữ tên và loại cũ. | Đạt | `screenshots/AT_06_02_error.png` |

Maven Surefire ghi `Tests run: 6, Failures: 0, Errors: 0, Skipped: 0`, thời gian kiểm thử 24,49 giây; lệnh kết thúc `BUILD SUCCESS`. Báo cáo máy đọc được nằm tại `selenium-tests/target/surefire-reports/TEST-org.springframework.samples.petclinic.selenium.namanh.PetSeleniumTests.xml`; bản văn bản nằm cùng thư mục.

Sau lượt chạy, MySQL có bốn thú của chủ 1: `Leo` và ba thú thử tương ứng với AT-05-01, AT-06-01, AT-06-02. Các ca thêm/sửa không hợp lệ không tạo thêm thú. Dữ liệu này là kết quả thực thi, không còn là dữ liệu mẫu sạch; trước khi chạy các ca hộp đen yêu cầu điều kiện đầu `P1` cần đặt lại MySQL và khởi động lại ứng dụng.

Ảnh chẩn đoán của các lượt lỗi mã kiểm thử trước đó đã được dọn khỏi thư mục `screenshots`. Lượt chạy cuối cùng đạt 6/6 ca; các ảnh trong bảng là bằng chứng tương ứng.
