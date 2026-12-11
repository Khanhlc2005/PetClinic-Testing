# Tổng hợp kết quả kiểm thử (phần chung, Trung quản lý)

Số liệu lấy từ `docs/<tên>/README.md` của từng người. Ô nào chưa có số liệu ghi "chưa có", không ước lượng. Hộp đen và Selenium của Trung chạy trên MySQL Server 8.0.46 cài trực tiếp (không Docker); hộp trắng chạy trên H2 / Mockito.

## Theo người và loại test

| Người | Loại | Tổng | Đạt | Không đạt | Mã test không đạt | Ghi chú |
|---|---|---|---|---|---|---|
| Khánh Bùi | Hộp trắng | 15 | 15 | 0 | | MySQL |
| Khánh Bùi | Hộp đen | 24 | 21 | 3 | BB-01-16, BB-02-05, BB-02-06 | MySQL |
| Khánh Bùi | Selenium | 6 | 5 | 1 | AT-01-04 | MySQL |
| Khánh Vũ | Hộp trắng, hộp đen, Selenium | chưa có | chưa có | chưa có | | |
| Nam Anh | Hộp trắng, hộp đen, Selenium | chưa có | chưa có | chưa có | | |
| Trung | Hộp trắng | 28 | 27 | 1 | WB-processNewVisitForm-P1_nullDate | JUnit, H2 |
| Trung | Hộp đen | 38 | 32 | 6 | BB-07-05, BB-07-13, BB-07-14, BB-07-15, BB-07-16, BB-08-17 | MySQL 8.0.46; 37 tự động + BB-08-17 thủ công |
| Trung | Selenium | 6 | 6 | 0 | | MySQL 8.0.46 |

Test hộp đen, hộp trắng, Selenium của Trung đã có: 72 test chạy, 65 đạt, 7 không đạt (quy về 3 lỗi: BUG-T01, BUG-T02, BUG-T03). Thêm 1 test tích hợp (`VetCacheKnownBugTests`, chỉ chạy với `-DrunKnownBugs=true`) không tính vào các số trên: chạy thì không đạt, cùng BUG-T03 (BB-08-17 đã xác nhận lỗi này trên MySQL).

## Tổng của những người đã có số liệu (Khánh Bùi + Trung)

| Loại | Tổng | Đạt | Không đạt |
|---|---|---|---|
| Hộp trắng | 43 | 42 | 1 |
| Hộp đen | 62 | 53 | 9 |
| Selenium | 12 | 11 | 1 |
| **Cộng** | **117** | **106** | **11** |

Lưu ý: yêu cầu của nhóm là hộp đen tối thiểu 72 test case cho cả nhóm (mỗi người ≥ 18). Hiện Khánh Bùi (24) và Trung (38: 37 tự động, 1 thủ công) đã vượt chỉ tiêu cá nhân; hai người còn lại chưa có.

## Lỗi theo mức độ (chỉ phần đã có)

| Mức độ | Số lỗi | Mã lỗi |
|---|---|---|
| Cao | 2 | BUG-K02, BUG-T02 (cùng nguyên nhân) |
| Trung bình | 2 | BUG-K01, BUG-T01 |
| Thấp đến trung bình | 1 | BUG-T03 (phụ thuộc quyết định D5) |

Chi tiết: `docs/bug-list.md`.

## Việc còn lại trước khi nộp
1. Chụp lại ảnh `BUG-T01-owner-page-blank-date.png` trên MySQL (ảnh hiện tại chụp ở lần chạy H2).
2. Nhận số liệu của Khánh Vũ và Nam Anh.
3. Nhóm chốt các quyết định D1..D8 trong SRS của Trung (nhất là D5, D2).
