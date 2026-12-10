# Tổng hợp kết quả kiểm thử (phần chung, Trung quản lý)

Số liệu lấy từ `docs/<tên>/README.md` của từng người. Ô nào chưa có số liệu ghi "chưa có", không ước lượng. **Số liệu của Trung (hộp đen, Selenium) chạy trên H2, không phải MySQL**; phải chạy lại trên MySQL rồi cập nhật.

## Theo người và loại test

| Người | Loại | Tổng | Đạt | Không đạt | Mã test không đạt | Ghi chú |
|---|---|---|---|---|---|---|
| Khánh Bùi | Hộp trắng | 15 | 15 | 0 | | MySQL |
| Khánh Bùi | Hộp đen | 24 | 21 | 3 | BB-01-16, BB-02-05, BB-02-06 | MySQL |
| Khánh Bùi | Selenium | 6 | 5 | 1 | AT-01-04 | MySQL |
| Khánh Vũ | Hộp trắng, hộp đen, Selenium | chưa có | chưa có | chưa có | | |
| Nam Anh | Hộp trắng, hộp đen, Selenium | chưa có | chưa có | chưa có | | |
| Trung | Hộp trắng | 28 | 27 | 1 | WB-processNewVisitForm-P1_nullDate | JUnit, H2 |
| Trung | Hộp đen | 37 | 32 | 5 | BB-07-05, BB-07-13, BB-07-14, BB-07-15, BB-07-16 | **H2, tạm**; thêm BB-08-17 thủ công chưa chạy |
| Trung | Selenium | 6 | 6 | 0 | | **H2, tạm** |

Test hộp đen, hộp trắng, Selenium của Trung đã có: 71 test chạy, 65 đạt, 6 không đạt (quy về 2 lỗi: BUG-T01, BUG-T02). Thêm 1 test tích hợp (`VetCacheKnownBugTests`, chỉ chạy với `-DrunKnownBugs=true`) không tính vào các số trên: chạy thì không đạt, BUG-T03.

## Tổng của những người đã có số liệu (Khánh Bùi + Trung)

| Loại | Tổng | Đạt | Không đạt |
|---|---|---|---|
| Hộp trắng | 43 | 42 | 1 |
| Hộp đen | 61 | 53 | 8 |
| Selenium | 12 | 11 | 1 |
| **Cộng** | **116** | **106** | **10** |

Lưu ý: yêu cầu của nhóm là hộp đen tối thiểu 72 test case cho cả nhóm (mỗi người ≥ 18). Hiện Khánh Bùi (24) và Trung (37, thêm 1 thủ công) đã vượt chỉ tiêu cá nhân; hai người còn lại chưa có.

## Lỗi theo mức độ (chỉ phần đã có)

| Mức độ | Số lỗi | Mã lỗi |
|---|---|---|
| Cao | 2 | BUG-K02, BUG-T02 (cùng nguyên nhân) |
| Trung bình | 2 | BUG-K01, BUG-T01 |
| Thấp đến trung bình | 1 | BUG-T03 (phụ thuộc quyết định D5) |

Chi tiết: `docs/bug-list.md`.

## Việc còn lại trước khi nộp
1. Chạy lại hộp đen và Selenium của Trung trên MySQL (máy có Docker); cập nhật các bảng và ghi lại BB-08-17.
2. Nhận số liệu của Khánh Vũ và Nam Anh.
3. Nhóm chốt các quyết định D1..D8 trong SRS của Trung (nhất là D5, D2).
