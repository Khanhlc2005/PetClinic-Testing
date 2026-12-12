# Kế hoạch viết mã kiểm thử hộp đen UC05–UC06

**Người phụ trách:** Nam Anh  
**Trạng thái:** Đã triển khai và thực thi; xem [kết quả 27 ca](09-blackbox-results.vi.md). Tài liệu này giữ lại thứ tự triển khai và tiêu chí kiểm tra.  
**Phạm vi:** 17 ca BB-05-01–17 và 10 ca BB-06-01–10. Sáu ca Selenium AT đã hoàn thành được giữ riêng, không dùng kết quả AT để tự động đánh dấu ca BB đạt.

## 1. Nguyên tắc thực hiện

1. Lấy kết quả mong đợi từ [SRS UC05–UC06](srs-uc05-uc06.vi.md) và bảng BB đã thống nhất. Nếu ứng dụng xử lý khác, để ca kiểm thử thất bại, lưu bằng chứng và ghi lỗi; không đổi kết quả mong đợi cho khớp mã nguồn.
2. Mỗi ca bắt đầu từ dữ liệu MySQL mẫu tương ứng `P1`, `P2` hoặc `P3` trong bảng thiết kế. `P2` và `P3` là dữ liệu mẫu có sẵn sau reset, không phải dữ liệu do ca trước tạo. Trước khi chạy từng ca, đặt lại MySQL rồi khởi động lại ứng dụng vì dữ liệu mẫu được nạp khi ứng dụng khởi động. Ghi thời gian và commit của lượt chạy.
3. Dùng Selenium để kiểm tra luồng người dùng và chụp ảnh. Dùng HTTP trực tiếp khi cần bỏ hẳn một trường khỏi yêu cầu, gửi giá trị mà trình duyệt không cho nhập hoặc đọc mã phản hồi 404. Ảnh giao diện không thay cho kiểm tra mã HTTP.
4. Kiểm tra dữ liệu sau khi gửi: mở lại trang chủ nuôi và, với ca dễ nhầm lẫn, đối chiếu bản ghi MySQL bằng truy vấn **chỉ đọc**. So sánh số lượng, mã thú, tên, ngày sinh, loại và chủ nuôi theo yêu cầu từng ca; không chỉ kiểm tra thông báo hoặc mã HTTP.
5. Ngày `D` được tính tại lúc chạy từng ca theo ngày của ứng dụng; ghi giá trị `D`, `D-1`, `D+1` thực tế. Giữ rõ khác biệt giữa `birthDate=` và **không gửi** `birthDate`.

## 2. Cấu trúc mã dự kiến

| Thành phần | Việc cần làm |
| --- | --- |
| `Uc05PetBlackBoxTests.java` | 17 phương thức `BB_05_01` đến `BB_05_17`, mỗi phương thức ánh xạ đúng một hàng trong bảng thiết kế. |
| `Uc06PetBlackBoxTests.java` | 10 phương thức `BB_06_01` đến `BB_06_10`. |
| `PetBlackBoxHttp.java` | Gửi GET/POST với `HttpClient`, mã hóa form UTF-8, **không tự theo redirect**, cho phép bỏ hẳn trường, lưu mã phản hồi/`Location`/nội dung trang lỗi. Dùng `-DbaseUrl` như Selenium hiện có. |
| Hỗ trợ đối chiếu dữ liệu | Truy vấn MySQL chỉ đọc bằng JDBC từ module `selenium-tests`, dùng URL và tài khoản cấu hình riêng cho test (`-DdbUrl`, `-DdbUser`, `-DdbPassword`). Chụp bản ghi trước/sau và kiểm tra đúng thú, đúng chủ nuôi. Không dùng SQL để tác động đến hành vi của ứng dụng trong thân ca. |
| `OwnerPetsPage`, `PetFormPage`, `PetBaseTest` | Tái dùng Page Object và khung ảnh đã có; bổ sung thao tác đọc giá trị form, lỗi trường và thông báo khi cần. Không thay mã ứng dụng PetClinic. |
| Bộ chạy cô lập | Script chạy **một mã BB mỗi lượt**: reset MySQL trên `3307`, khởi động web `8081`, đợi web sẵn sàng, chạy đúng phương thức JUnit, lưu báo cáo Surefire và ảnh theo mã ca, dừng web trước lượt kế tiếp. Script tiếp tục các ca còn lại khi một ca phát hiện lỗi ứng dụng. |

Script chỉ quản lý tiến trình web do chính nó khởi động; người chạy dừng phiên web hiện tại trước khi chạy toàn bộ. Có lệnh chạy riêng một ca để tái hiện lỗi. Tập ảnh và báo cáo của từng ca được lưu trước khi Maven chạy ca kế tiếp, vì báo cáo Surefire cho cùng lớp có thể bị ghi đè.

## 3. Ánh xạ 27 ca sang cách thực hiện

| Nhóm | Các mã ca | Cách kiểm tra chính |
| --- | --- | --- |
| UC05 qua giao diện (11) | BB-05-01, 03–10, 15, 17 | Mở form từ chủ nuôi, nhập giá trị đúng như bảng, kiểm tra lỗi hoặc chuyển trang và thông báo; mở lại chi tiết chủ nuôi, đối chiếu bản ghi. BB-05-04/05 dùng đúng 30/31 ký tự; BB-05-07 kiểm tra `Léo`; BB-05-08 và 17 giữ nguyên khoảng trắng đầu/cuối khi nhập. |
| UC05 qua HTTP (6) | BB-05-02, 11–14, 16 | Gửi form với trường rỗng, trường bị bỏ, ngày sai định dạng hoặc loại `dragon`; kiểm tra nội dung lỗi và dữ liệu không đổi. BB-05-16 kiểm tra riêng cả GET và POST với chủ `9999`, đều phải 404. |
| UC06 qua giao diện (5) | BB-06-01–04, 06 | Mở đúng liên kết sửa thú từ trang chủ 3, kiểm tra form điền sẵn, gửi thay đổi hoặc dữ liệu sai; xác nhận pet ID 3, `Rosy`/`Jewel` và số thú sau khi gửi. BB-06-03 dùng đúng `jEwEl`; BB-06-06 dùng `D+1`. |
| UC06 qua HTTP (5) | BB-06-05, 07–10 | Bỏ hẳn `birthDate` hoặc `type` trong POST; kiểm tra form lỗi và bản ghi cũ. BB-06-08–10 kiểm tra cả GET/POST cho ID thú không có, thú thuộc chủ khác và ID chủ không có; phản hồi 500 không đạt yêu cầu 404. |

**Tổng:** 16 ca có đường chính qua Selenium và 11 ca cần HTTP trực tiếp. Với ca HTTP, vẫn mở trang kết quả hoặc trang lỗi trong Chrome để chụp ảnh khi cần; mã HTTP được khẳng định bằng `HttpClient`.

## 4. Thứ tự viết và kiểm tra mã

1. **Dựng phần hỗ trợ và chạy thử 3 ca đại diện.** Thêm lớp HTTP, ảnh và truy vấn dữ liệu chỉ đọc; biên dịch module. Viết BB-05-01 (thành công), BB-05-11 (trường bị bỏ) và BB-05-16 (404) trước để kiểm tra ba kiểu kết quả. Nếu BB-05-16 thất bại vì ứng dụng trả 500, xác nhận bộ kiểm thử ghi nhận thất bại và ảnh đúng, không sửa kỳ vọng.
2. **Hoàn thành 17 ca UC05.** Viết theo thứ tự phân vùng tên → biên độ dài → trùng tên → ngày sinh → loại → chủ nuôi và chuẩn hóa. Đối chiếu từng phương thức với ID, dữ liệu vào và điều kiện đầu trong bảng BB.
3. **Hoàn thành 10 ca UC06.** Viết ca sửa hợp lệ/không đổi trước; tiếp đến trùng tên, trường thiếu, ngày tương lai; cuối cùng các trường hợp ID và quan hệ sai. Với ca lỗi, so sánh bản ghi pet ID 3 và `Jewel` trước/sau để chứng minh không sửa nhầm.
4. **Tạo lệnh chạy cô lập.** Chạy từng mã BB với reset và khởi động lại app; ghi lại log, XML Surefire và ảnh theo ca. Chuẩn bị lệnh chạy riêng một ca để người dùng có thể quan sát Chrome và chụp thêm ảnh thủ công.
5. **Chạy và ghi kết quả.** Thực thi 27 ca trên MySQL, ghi kết quả thực tế/trạng thái/mã lỗi vào bảng hoặc một báo cáo kết quả riêng có liên kết tới bảng thiết kế. Đối với ca không đạt, lưu yêu cầu gửi, mã HTTP hoặc lỗi trường, ảnh và dữ liệu trước/sau; lập mã `BUG-*` để Trung tổng hợp. Kiểm tra lại ma trận truy vết FR ↔ BB và tổng số 17 + 10.

## 5. Điều kiện hoàn thành

- Có đúng 27 phương thức JUnit mang ID BB-05-01–17 và BB-06-01–10, biên dịch thành công và chạy được riêng từng ca.
- Mỗi ca có dữ liệu đầu đúng bảng thiết kế, kiểm tra đủ phản hồi giao diện/HTTP **và** trạng thái lưu khi yêu cầu đòi hỏi; ca lỗi ứng dụng được ghi là **Không đạt**, không bị bỏ qua.
- Có báo cáo 27 kết quả thực tế, ảnh/log cho các ca không đạt và bằng chứng cho các ca quan trọng. Sáu ca AT và 11 ca hộp trắng hiện có không được cộng thay cho 27 ca BB.
