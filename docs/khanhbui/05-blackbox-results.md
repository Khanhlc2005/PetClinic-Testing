# Kết quả kiểm thử hộp đen UC01, UC02 (Khánh Bùi)

- Người chạy: Khánh Bùi. Lớp test: `Uc01Uc02BlackBoxTests` (project `selenium-tests/`).
- Môi trường: ứng dụng chạy profile `mysql` ở `localhost:8080`, DB được đặt lại bằng `scripts/reset-db.sh` trước khi chạy.
- Lệnh: `cd selenium-tests && ../mvnw -f pom.xml test`.
- Kết quả: **24 test, 21 đạt, 3 không đạt** (BB-01-16, BB-02-05, BB-02-06). Kỳ vọng không bị sửa để cho đạt.
- Mã test Java dùng dấu gạch dưới (`BB_01_01`). Kỹ thuật: BDT = bảng quyết định, PVTĐ = phân vùng tương đương, GTB = phân tích giá trị biên.
- Điều kiện trước chung: ứng dụng chạy, DB có 10 chủ nuôi mẫu. Test tạo dữ liệu thêm dùng tiền tố họ duy nhất `Bnk<thời gian base36>`.

## UC01 – Tìm chủ nuôi

| ID | Mã YC | Kỹ thuật | Mô tả | Các bước | Dữ liệu vào | Kết quả mong đợi | Kết quả thực tế | Trạng thái | Mã lỗi |
|---|---|---|---|---|---|---|---|---|---|
| BB-01-01 | FR-01-01, 03 | BDT (1 kết quả) | Một kết quả chuyển thẳng đến chi tiết | Mở `/owners/find`, nhập, bấm Find Owner | `Franklin` | Chuyển đến `/owners/1`, hiện George Franklin | Đúng | Đạt | |
| BB-01-02 | FR-01-01 | BDT (nhiều kết quả) | Nhiều kết quả hiện danh sách | như trên | `Davis` | Danh sách 2 dòng, không phân trang | Đúng | Đạt | |
| BB-01-03 | FR-01-04 | BDT (0 kết quả) | Không có kết quả hiện lỗi | như trên | `Zzzz` | Ở lại trang tìm, lỗi "has not been found" dưới ô họ | Đúng | Đạt | |
| BB-01-04 | FR-01-02, 05 | PVTĐ: ô trống | Ô trống liệt kê tất cả | như trên | rỗng | Trang 1 có 5 dòng, có phân trang ≥ 2 trang | Đúng | Đạt | |
| BB-01-05 | FR-01-02, 09 | PVTĐ: khoảng trắng | Khoảng trắng như ô trống | như trên | `"   "` | Giống BB-01-04 | Đúng | Đạt | |
| BB-01-06 | FR-01-01 | PVTĐ: phần đầu họ | Tìm theo phần đầu họ | như trên | `Es` | 2 dòng: Maria Escobito, Carlos Estaban | Đúng | Đạt | |
| BB-01-07 | FR-01-08 | PVTĐ: khác hoa thường | Không phân biệt hoa thường | như trên | `franklin` | Tìm ra Franklin (`/owners/1`) | Đúng | Đạt | |
| BB-01-08 | FR-01-09 | PVTĐ: khoảng trắng thừa | Bỏ khoảng trắng cuối | như trên | `"Franklin "` | Chuyển đến `/owners/1` | Đúng | Đạt | |
| BB-01-09 | FR-01-05 | Số trang hợp lệ | Trang 2 hiện chủ nuôi tiếp theo | `GET /owners?page=2` | rỗng, `page=2` | Trang hiện số 2, các dòng khác trang 1 | Đúng | Đạt | |
| BB-01-10 | FR-01-07 | GTB số trang | `page=0` về trang 1 | `GET /owners?page=0` (không theo redirect) | `page=0` | 302 về `/owners?page=1` | 302, `/owners?page=1` | Đạt | |
| BB-01-11 | FR-01-07 | GTB số trang | `page=-1` về trang 1 | như trên | `page=-1` | 302 về `/owners?page=1` | 302, `/owners?page=1` | Đạt | |
| BB-01-12 | FR-01-07 | GTB số trang | Vượt trang cuối về trang 1 | như trên | `page=999` | 302 về `/owners?page=1` | 302, `/owners?page=1` | Đạt | |
| BB-01-13 | FR-01-07 | Sai định dạng | Không trả 500 | `GET /owners?page=abc` | `page=abc` | Không phải 500 (400 hoặc về trang 1) | 400 | Đạt | |
| BB-01-14 | FR-01-05 | GTB | 5 chủ nuôi vừa 1 trang | Tạo 5 chủ nuôi cùng tiền tố, tìm tiền tố | 5 chủ nuôi | 1 trang, 5 dòng, không phân trang | Đúng | Đạt | |
| BB-01-15 | FR-01-05 | GTB | 6 chủ nuôi cần 2 trang | Tạo 6 chủ nuôi, tìm tiền tố | 6 chủ nuôi | 2 trang, trang 1 có 5 dòng | Đúng | Đạt | |
| BB-01-16 | FR-01-06 | Giữ điều kiện tìm | Bấm sang trang 2 vẫn giữ họ đã tìm | Tạo 6 chủ nuôi, tìm tiền tố, bấm trang 2 | 6 chủ nuôi cùng tiền tố | Trang 2 chỉ có 1 chủ nuôi của tiền tố | Trang 2 có **5 dòng** (liên kết trang chỉ là `?page=2`, mất `lastName`) | **Không đạt** | BUG-K01 |
| BB-01-17 | FR-01-10 | An toàn dữ liệu nhập | Chuỗi SQL injection | Nhập vào ô họ, tìm | `' OR '1'='1` | "has not been found", không lỗi máy chủ | Đúng | Đạt | |

## UC02 – Xem chi tiết chủ nuôi

| ID | Mã YC | Kỹ thuật | Mô tả | Các bước | Dữ liệu vào | Kết quả mong đợi | Kết quả thực tế | Trạng thái | Mã lỗi |
|---|---|---|---|---|---|---|---|---|---|
| BB-02-01 | FR-02-01 | PVTĐ: hợp lệ | Hiện đủ thông tin và thú | Mở `/owners/1` | id 1 | George Franklin, 110 W. Liberty St., Madison, 6085551023, thú Leo | Đúng | Đạt | |
| BB-02-02 | FR-02-02 | PVTĐ: nhiều thú | Hiện cả hai thú | Mở `/owners/3` | id 3 | Rosy và Jewel | Đúng | Đạt | |
| BB-02-03 | FR-02-03 | PVTĐ: có lịch khám | Hiện đúng lịch khám | Mở `/owners/6` | id 6 | Samantha: 2010-03-04 rabies shot, 2008-09-04 spayed; Max: 2011-03-04 rabies shot, 2009-06-04 neutered | Đúng | Đạt | |
| BB-02-04 | FR-02-04 | PVTĐ: không có thú | Chủ nuôi mới tạo | Tạo chủ nuôi qua HTTP, mở trang chi tiết | chủ nuôi mới | Hiện thông tin, phần thú trống, mã 200 | Đúng | Đạt | |
| BB-02-05 | FR-02-05 | GTB: id không tồn tại | Mã 404 | `GET /owners/9999` | id 9999 | Mã 404, trang lỗi rõ ràng | Mã **500** | **Không đạt** | BUG-K02 |
| BB-02-06 | FR-02-05 | GTB: id nhỏ nhất | Mã 404 | `GET /owners/0` | id 0 | Mã 404 | Mã **500** | **Không đạt** | BUG-K02 |
| BB-02-07 | FR-02-06 | Sai định dạng | Không trả 500 | `GET /owners/abc` | `abc` | 400 hoặc 404 | 400 | Đạt | |

Ảnh chụp màn hình các test lỗi: `screenshots/BB_01_16.png`, `screenshots/BB_02_05.png`, `screenshots/BB_02_06.png`.
