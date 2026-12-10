# Dàn ý slide thuyết trình (nhóm; do Trung soạn, chưa làm file .pptx)

Thời lượng đề xuất 15 phút, 14 slide. Số liệu trong dàn ý này là số hiện có; cập nhật trước khi trình bày.

| # | Tiêu đề | Ý chính (3 đến 5 ý) | Số liệu, ảnh cần chèn |
|---|---|---|---|
| 1 | Tên đề tài, nhóm | Kiểm thử Spring PetClinic; 4 thành viên, mỗi người 2 chức năng | Sơ đồ phân công |
| 2 | Mục tiêu và phạm vi | 8 use case; 3 kỹ thuật: hộp đen, hộp trắng, tự động; ngoài phạm vi: đăng nhập, phân quyền, xóa dữ liệu | Biểu đồ use case tổng quát |
| 3 | Hệ thống được kiểm thử | PetClinic: Spring MVC, Thymeleaf, JPA; chạy MySQL (JUnit dùng H2) | Ảnh trang chủ, ERD 7 bảng |
| 4 | Môi trường và công cụ | JDK 17, JUnit 5, Mockito, Selenium 4.54, JaCoCo; commit `1a87d29` | Bảng phiên bản |
| 5 | Quy trình | SRS viết ngược từ phần mềm, kỳ vọng lấy từ SRS chứ không từ code; review chéo theo vòng | Sơ đồ quy trình, lịch 08 đến 18/12 |
| 6 | Kiểm thử hộp đen | Phân vùng tương đương, giá trị biên, bảng quyết định; mã `BB-<uc>-<số>` | Ví dụ biên mô tả 255/256, ngày hôm qua/hôm nay/ngày mai |
| 7 | Kiểm thử hộp trắng | CFG, V(G) = số điểm quyết định + 1, đường cơ sở, kiểm thử vòng lặp | CFG `PetTypeFormatter.parse`, bảng 11 hàm |
| 8 | Tự động hóa | JUnit + Mockito cho hộp trắng; Selenium (Page Object, explicit wait, chụp ảnh khi lỗi) | Cấu trúc thư mục test |
| 9 | Kết quả hộp trắng | Số test, đạt, không đạt theo người | Bảng từ `results-summary.md`, JaCoCo 4 hàm của Trung đạt 100% dòng |
| 10 | Kết quả hộp đen | Tổng test, số đạt, số không đạt, quy về bao nhiêu lỗi | Biểu đồ cột theo người |
| 11 | Kết quả Selenium | 24 kịch bản (6 mỗi người); luồng đầy đủ thêm chủ nuôi, thú, lịch khám | Ảnh chụp luồng AT-07-04 |
| 12 | Các lỗi tìm được | Mất điều kiện tìm khi chuyển trang; ID sai trả 500; lịch khám không ngày được lưu; cache bác sĩ | Ảnh `BB_07_13.png`, `BUG-T01-owner-page-blank-date.png`, bảng mức độ |
| 13 | Bài học và hạn chế | Kỳ vọng từ SRS tìm ra lỗi mà test chép hành vi sẽ bỏ sót; trình duyệt chặn nhưng server vẫn phải tự kiểm tra; hạn chế: dữ liệu mẫu H2 khác MySQL (đã chạy lại hộp đen, Selenium trên MySQL) | Ví dụ AT-07-03 |
| 14 | Kết luận và hướng phát triển | Tổng kết số liệu; sửa lỗi và chạy hồi quy; thêm kiểm thử hiệu năng, đa ngôn ngữ | Bảng tổng |

Gợi ý chia lời: mỗi người trình bày 2 use case của mình ở slide 9 đến 12 (3 phút mỗi người), vì mỗi người có đủ ba loại test để trả lời khi bị hỏi riêng.
