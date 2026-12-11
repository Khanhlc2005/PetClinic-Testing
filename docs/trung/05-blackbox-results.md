# Kết quả kiểm thử hộp đen UC07, UC08 (Trung)

- Người chạy: Trung. Lớp test: `Uc07Uc08BlackBoxTests` (project `selenium-tests/`, package `...selenium.trung`). Tất cả gửi HTTP trực tiếp (không qua ô nhập của trình duyệt, vốn chặn ngày sai), nên kiểm tra được phía server.
- **Môi trường: ứng dụng chạy profile `mysql` trên MySQL Server 8.0.46 ở `localhost:8080`** (cài trực tiếp, không dùng Docker; xem `00-environment.md`). Trước đó bộ test đã chạy trên H2 và cho cùng kết quả (37 test, 32 đạt, 5 không đạt, cùng 5 test lỗi).
- Lệnh: `cd selenium-tests && ../mvnw -f pom.xml test -Dtest=Uc07Uc08BlackBoxTests`.
- Kết quả: **37 test tự động, 32 đạt, 5 không đạt** (BB-07-05, BB-07-13, BB-07-14, BB-07-15, BB-07-16), quy về 2 lỗi (BUG-T01, BUG-T02). Thêm 1 test thủ công BB-08-17 (cache) **chạy trên MySQL, không đạt** (BUG-T03).
- Kỳ vọng lấy từ SRS, không sửa sau khi chạy. Kỹ thuật: GTB = phân tích giá trị biên, PVTĐ = phân vùng tương đương, BDT = bảng quyết định.
- Mỗi test dùng chủ nuôi và thú mới tạo (tiền tố `Trg<base36>`) nên không đụng dữ liệu mẫu. Hậu tố `;jsessionid=...` trong `Location` được bỏ qua vì client HTTP không giữ cookie.
- Ảnh minh chứng của test lỗi: `screenshots/BB_07_05.png`, `BB_07_13.png`..`BB_07_16.png` (hiển thị phản hồi cuối cùng cùng mã trạng thái).

## UC07: Thêm lịch khám

Dữ liệu chung: `D` = ngày hôm nay của máy chạy test. Đường dẫn form: `/owners/{ownerId}/pets/{petId}/visits/new`.

| ID | Mã YC | Kỹ thuật | Mô tả | Dữ liệu vào | Kết quả mong đợi | Kết quả thực tế | Trạng thái | Mã lỗi |
|---|---|---|---|---|---|---|---|---|
| BB-07-01 | FR-07-03 | GTB ngày | Hôm qua | `date=D-1`, mô tả hợp lệ | 200, form hiện lại, lỗi dưới ô ngày "Visit date must be in the future", không lưu | đúng | Đạt | |
| BB-07-02 | FR-07-03 | GTB ngày | Hôm nay | `date=D` | như trên | đúng | Đạt | |
| BB-07-03 | FR-07-03, 07, 08 | GTB ngày | Ngày mai | `date=D+1` | 302 về `/owners/{id}`; lịch khám (ngày, mô tả) hiện ở trang chủ nuôi | đúng | Đạt | |
| BB-07-04 | FR-07-03 | PVTĐ ngày | Ngày rất xa | `date=2999-12-31` | 302, lưu được | đúng | Đạt | |
| BB-07-05 | FR-07-02 | PVTĐ ngày không hợp lệ | Ngày để trống | `date=` (rỗng) | 200, lỗi ở ô ngày, không lưu | **302 về trang chủ nuôi; lịch khám được lưu với ngày trống** | **Không đạt** | BUG-T01 |
| BB-07-06 | FR-07-04 | PVTĐ ngày không hợp lệ | Ngày không tồn tại | `date=2026-13-45` | 200, lỗi ở ô ngày, không 500, không lưu | đúng | Đạt | |
| BB-07-07 | FR-07-04 | PVTĐ ngày không hợp lệ | Không phải ngày | `date=abc` | như trên | đúng | Đạt | |
| BB-07-08 | FR-07-05 | GTB mô tả | 0 ký tự | `description=` | 200, lỗi ở ô mô tả | đúng | Đạt | |
| BB-07-09 | FR-07-05 | PVTĐ mô tả | Chỉ khoảng trắng | `description="     "` | 200, lỗi ở ô mô tả | đúng | Đạt | |
| BB-07-10 | FR-07-06 | GTB mô tả | 1 ký tự | `description=Q` | 302, lưu | đúng | Đạt | |
| BB-07-11 | FR-07-06, 08 | GTB mô tả | 255 ký tự | mô tả 255 ký tự | 302, lưu, hiện đủ 255 ký tự | đúng | Đạt | |
| BB-07-12 | FR-07-06 | GTB mô tả | 256 ký tự | mô tả 256 ký tự | 200, lỗi ở ô mô tả, không 500, không lưu | đúng | Đạt | |
| BB-07-13 | FR-07-09 | PVTĐ định danh | Chủ nuôi không tồn tại (GET) | `GET /owners/9999/pets/1/visits/new` | 404 | **500** | **Không đạt** | BUG-T02 |
| BB-07-14 | FR-07-09 | PVTĐ định danh | Thú không tồn tại | `GET /owners/{id}/pets/99999/visits/new` | 404 | **500** | **Không đạt** | BUG-T02 |
| BB-07-15 | FR-07-09 | PVTĐ định danh | Thú thuộc chủ nuôi khác | `GET /owners/1/pets/7/visits/new` (thú 7 thuộc chủ nuôi 6) | 404 | **500** | **Không đạt** | BUG-T02 |
| BB-07-16 | FR-07-09 | PVTĐ định danh | Gửi lịch khám cho chủ nuôi không tồn tại | `POST /owners/9999/pets/1/visits/new` ngày mai, mô tả hợp lệ | 404, không lưu | **500** | **Không đạt** | BUG-T02 |
| BB-07-17 | FR-07-01 | Nội dung form | Form hiện thú, chủ nuôi, ngày mặc định | `GET` form của thú mới tạo | có tên thú, tên chủ nuôi, ngày sinh; ô ngày có `value` và `min` = ngày mai | đúng | Đạt | |
| BB-07-18 | FR-07-01, 08 | Nội dung form | Bảng "Previous Visits" | `GET /owners/6/pets/7/visits/new` | có "rabies shot" và "spayed" (không so ngày vì dữ liệu mẫu H2 và MySQL khác nhau) | đúng | Đạt | |
| BB-07-19 | FR-07-10 | Giữ giá trị khi lỗi | Giá trị đã nhập còn trong form | `date=D-3`, mô tả duy nhất | 200, `value="..."` của cả hai ô còn nguyên, không lưu | đúng | Đạt | |
| BB-07-20 | FR-07-11 | Chỉ nhận trường khai báo | Tham số thừa `id=1` bị bỏ qua | thêm `id=1` vào form thú mới | 302; lịch khám mới được lưu; trang `/owners/6` giống hệt trước khi gửi (lịch khám số 1 không bị ghi đè) | đúng | Đạt | |
| BB-07-21 | NFR-04 | An toàn dữ liệu nhập | Mô tả chứa `<script>` | `description=<script>window.__trg=1</script>...` | 302; trang chủ nuôi hiện dạng `&lt;script&gt;`, không có thẻ script thô | đúng | Đạt | |

## UC08: Xem danh sách bác sĩ

| ID | Mã YC | Kỹ thuật | Mô tả | Dữ liệu vào | Kết quả mong đợi | Kết quả thực tế | Trạng thái | Mã lỗi |
|---|---|---|---|---|---|---|---|---|
| BB-08-01 | FR-08-01 | Mặc định | Không có tham số page | `GET /vets.html` | 200, 5 dòng: James Carter ... Henry Stevens | đúng | Đạt | |
| BB-08-02 | FR-08-01 | Số trang hợp lệ | Trang cuối | `page=2` | 200, đúng 1 dòng "Sharon Jenkins \| none" | đúng | Đạt | |
| BB-08-03 | FR-08-04 | GTB số trang | Trang 0 | `page=0` | 302 về `/vets.html?page=1` | đúng | Đạt | |
| BB-08-04 | FR-08-04 | GTB số trang | Trang âm | `page=-1` | 302 về trang 1 | đúng | Đạt | |
| BB-08-05 | FR-08-04 | GTB số trang | Trang cuối + 1 | `page=3` | 302 về trang 1 | đúng | Đạt | |
| BB-08-06 | FR-08-05 | PVTĐ không hợp lệ | Không phải số | `page=abc` | không phải 5xx (400 hoặc redirect) | 400 | Đạt | |
| BB-08-07 | FR-08-05 | PVTĐ không hợp lệ | Giá trị rỗng | `page=` | không phải 5xx | 200 (dùng trang 1) | Đạt | |
| BB-08-08 | FR-08-05 | GTB kiểu dữ liệu | Số lớn hơn int | `page=99999999999` | không phải 5xx | 400 | Đạt | |
| BB-08-09 | FR-08-02 | PVTĐ chuyên khoa | 0 chuyên khoa | James Carter | "James Carter \| none" | đúng | Đạt | |
| BB-08-10 | FR-08-02 | PVTĐ chuyên khoa | 1 chuyên khoa | Helen Leary | "Helen Leary \| radiology" | đúng | Đạt | |
| BB-08-11 | FR-08-02 | PVTĐ chuyên khoa | Nhiều chuyên khoa | Linda Douglas | "Linda Douglas \| dentistry surgery" (chữ cái) | đúng | Đạt | |
| BB-08-12 | FR-08-03 | Điều hướng | Trang 1 | `page=1` | có liên kết trang 2, "next", "last"; trang 1 không phải liên kết | đúng | Đạt | |
| BB-08-13 | FR-08-03 | Điều hướng | Trang cuối | `page=2` | có liên kết về trang 1; không có liên kết trang 3 hay trang 2 | đúng | Đạt | |
| BB-08-14 | FR-08-06 | JSON | `/vets` | `GET /vets` | 200, `application/json`, 6 bác sĩ, đủ chuyên khoa | đúng | Đạt | |
| BB-08-15 | FR-08-06 | JSON | `/vets` không phân trang | `GET /vets?page=2` | vẫn 6 bác sĩ | đúng | Đạt | |
| BB-08-16 | FR-08-06 | JSON/XML | Accept xml | `Accept: application/xml` | 200 hoặc 406, không 500 | 200 | Đạt | |
| BB-08-17 | FR-08-07 | Thủ công, cần SQL | Bác sĩ mới có hiện ngay không | xem quy trình dưới | bác sĩ mới hiện khi tải lại | **sau khi `INSERT` bác sĩ vào MySQL (DB 7 bác sĩ), `/vets` vẫn trả 6 bác sĩ và trang 2 của `/vets.html` không có `CacheProbe`**; đã dọn dòng thử (DB về 6). Cùng kết quả ở mức tích hợp (`KB_vetCache_newVetIsVisible`) | **Không đạt** | BUG-T03 |

Quy trình BB-08-17 (đã chạy trên MySQL 8.0.46): 1. Chạy ứng dụng profile `mysql` (với Docker thì `scripts/reset-db.sh` trước). 2. Mở `/vets.html` và `/vets`, ghi số bác sĩ (6). 3. `mysql -u petclinic -ppetclinic petclinic -e "INSERT INTO vets (first_name,last_name) VALUES ('TrgProbe','CacheProbe');"` (với Docker: `docker compose exec mysql mysql ...`). 4. Tải lại cả hai trang. 5. Dọn: `DELETE FROM vets WHERE last_name='CacheProbe';` (hoặc `reset-db.sh`). Kỳ vọng: bác sĩ mới hiện ở trang 2 (7 bác sĩ).

## Lệnh `curl` tương đương (dựng lại bằng Postman)

```
# BB-07-01 / 02 / 03: ngày hôm qua, hôm nay, ngày mai (đổi OWNER, PET cho phù hợp)
curl -i -H "Accept-Language: en" -d "date=2026-12-09&description=test" http://localhost:8080/owners/OWNER/pets/PET/visits/new
# BB-07-05: ngày trống (lỗi: trả 302 thay vì form báo lỗi)
curl -i -d "date=&description=no date" http://localhost:8080/owners/OWNER/pets/PET/visits/new
# BB-07-06 / 07: ngày sai
curl -i -d "date=2026-13-45&description=test" http://localhost:8080/owners/OWNER/pets/PET/visits/new
# BB-07-13..16: định danh sai (lỗi: trả 500)
curl -i http://localhost:8080/owners/9999/pets/1/visits/new
curl -i http://localhost:8080/owners/1/pets/7/visits/new
curl -i -d "date=2026-12-20&description=test" http://localhost:8080/owners/9999/pets/1/visits/new
# BB-07-20: tham số thừa id=1
curl -i -d "id=1&date=2026-12-20&description=test" http://localhost:8080/owners/OWNER/pets/PET/visits/new
# UC08
curl -i "http://localhost:8080/vets.html?page=0"      # 302 về page=1
curl -i "http://localhost:8080/vets.html?page=abc"    # 400
curl -i http://localhost:8080/vets                    # JSON 6 bác sĩ
curl -i -H "Accept: application/xml" http://localhost:8080/vets
```

## Ma trận yêu cầu và test

| Yêu cầu | Test |
|---|---|
| FR-07-01 | BB-07-17, BB-07-18, AT-07-01, AT-07-04 |
| FR-07-02 | BB-07-05, WB-processNewVisitForm-P1_nullDate |
| FR-07-03 | BB-07-01..04, AT-07-03, WB-processNewVisitForm-P3, P3_today |
| FR-07-04 | BB-07-06, BB-07-07 |
| FR-07-05 | BB-07-08, BB-07-09, AT-07-02, WB-processNewVisitForm-P2 |
| FR-07-06 | BB-07-10, BB-07-11, BB-07-12 |
| FR-07-07 | BB-07-03, AT-07-01, AT-07-04, WB-processNewVisitForm-P1 |
| FR-07-08 | BB-07-03, BB-07-11, BB-07-18, AT-07-01, AT-07-04 |
| FR-07-09 | BB-07-13..16, WB-loadPetWithVisit-P2, P3 |
| FR-07-10 | BB-07-19 |
| FR-07-11 | BB-07-20 |
| FR-08-01 | BB-08-01, BB-08-02, AT-08-01, WB-showVetList-P1 |
| FR-08-02 | BB-08-09, BB-08-10, BB-08-11, AT-08-01 |
| FR-08-03 | BB-08-12, BB-08-13, AT-08-01, AT-08-02 |
| FR-08-04 | BB-08-03..05, AT-08-02, WB-showVetList-P2, B0, BNegative, BLastPlus1 |
| FR-08-05 | BB-08-06, BB-08-07, BB-08-08 |
| FR-08-06 | BB-08-14, BB-08-15, BB-08-16 |
| FR-08-07 | BB-08-17 (không đạt trên MySQL), `VetCacheKnownBugTests` |
| FR-08-08 | WB-showVetList-EmptyPage1, EmptyPage2 (không tạo được 0 bác sĩ qua giao diện) |
